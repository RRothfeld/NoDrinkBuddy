package de.nodrinkbuddy.app.ui;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.provider.ContactsContract;
import android.provider.Settings;
import android.telephony.SmsManager;

import de.nodrinkbuddy.app.R;
import de.nodrinkbuddy.app.data.Models;

import java.util.ArrayList;
import java.util.List;

public final class BuddyTelephonyHelper {
    private BuddyTelephonyHelper() {}

    public static final class PickedContact {
        public final String name;
        public final String phoneNumber;

        public PickedContact(String name, String phoneNumber) {
            this.name = name;
            this.phoneNumber = phoneNumber;
        }
    }

    public static final class SmsResult {
        public final boolean success;
        public final boolean openedApp;
        public final int sentCount;
        public final String message;

        private SmsResult(boolean success, boolean openedApp, int sentCount, String message) {
            this.success = success;
            this.openedApp = openedApp;
            this.sentCount = sentCount;
            this.message = message;
        }

        public static SmsResult sentDirectly(Context context, int count) {
            return new SmsResult(true, false, count, context.getString(R.string.sms_sent_directly, count));
        }

        public static SmsResult openedSmsApp(Context context, int count) {
            return new SmsResult(true, true, count, context.getString(R.string.sms_opened_app));
        }

        public static SmsResult failed(String reason) {
            return new SmsResult(false, false, 0, reason);
        }
    }

    public static boolean hasCallPermission(Context context) {
        return context.checkSelfPermission(Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED;
    }

    public static boolean hasSmsPermission(Context context) {
        return context.checkSelfPermission(Manifest.permission.SEND_SMS) == PackageManager.PERMISSION_GRANTED;
    }

    /**
     * Places an immediate call if CALL_PHONE is granted; otherwise opens the dialer pre-filled.
     */
    public static boolean placeCall(Context context, String rawPhoneNumber) {
        String sanitized = sanitizePhoneNumber(rawPhoneNumber);
        Uri uri = Uri.parse("tel:" + Uri.encode(sanitized));
        if (hasCallPermission(context)) {
            Intent intent = new Intent(Intent.ACTION_CALL, uri);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return true;
        } else {
            Intent intent = new Intent(Intent.ACTION_DIAL, uri);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return false;
        }
    }

    /**
     * Sends multipart SMS directly if SEND_SMS is granted; otherwise seamlessly opens the user's
     * default SMS app pre-filled with all buddy numbers and the message (requires no restricted
     * Android 13+ permission).
     */
    public static SmsResult sendSmsToAllBuddies(Context context, List<Models.Buddy> buddies, String message) {
        if (buddies == null || buddies.isEmpty()) {
            return SmsResult.failed(context.getString(R.string.sms_err_no_buddies));
        }
        String cleanText = message == null ? "" : message.trim();
        if (cleanText.isEmpty()) {
            return SmsResult.failed(context.getString(R.string.sms_err_empty));
        }

        if (!hasSmsPermission(context)) {
            return openSmsComposerFallback(context, buddies, cleanText);
        }

        try {
            SmsManager smsManager = getSmsManager(context);
            ArrayList<String> parts = smsManager.divideMessage(cleanText);
            int sentCount = 0;
            for (Models.Buddy buddy : buddies) {
                String number = sanitizePhoneNumber(buddy.phoneNumber);
                if (!number.isEmpty()) {
                    if (parts.size() > 1) {
                        smsManager.sendMultipartTextMessage(number, null, parts, null, null);
                    } else {
                        smsManager.sendTextMessage(number, null, cleanText, null, null);
                    }
                    sentCount++;
                }
            }
            if (sentCount > 0) {
                return SmsResult.sentDirectly(context, sentCount);
            }
            return SmsResult.failed(context.getString(R.string.sms_err_no_numbers));
        } catch (Exception e) {
            return openSmsComposerFallback(context, buddies, cleanText);
        }
    }

    public static SmsResult openSmsComposerFallback(Context context, List<Models.Buddy> buddies, String message) {
        StringBuilder recipients = new StringBuilder();
        int count = 0;
        for (Models.Buddy b : buddies) {
            String n = sanitizePhoneNumber(b.phoneNumber);
            if (!n.isEmpty()) {
                if (recipients.length() > 0) recipients.append(';');
                recipients.append(n);
                count++;
            }
        }
        if (count == 0) {
            return SmsResult.failed(context.getString(R.string.sms_err_no_numbers));
        }
        try {
            Intent intent = new Intent(Intent.ACTION_SENDTO);
            intent.setData(Uri.parse("smsto:" + recipients));
            intent.putExtra("sms_body", message);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
            return SmsResult.openedSmsApp(context, count);
        } catch (Exception e) {
            return SmsResult.failed(context.getString(R.string.sms_err_no_app));
        }
    }

    /**
     * Shares the help message via any installed messenger (WhatsApp, Signal, Telegram, etc.)
     * without requiring any sensitive Android permissions.
     */
    public static boolean shareMessageToMessenger(Context context, String message) {
        try {
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, message);
            Intent chooser = Intent.createChooser(intent, context.getString(R.string.share_chooser_title));
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(chooser);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    public static void openAppInfoSettings(Context context) {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.fromParts("package", context.getPackageName(), null));
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(intent);
    }

    public static PickedContact extractPickedPhoneContact(Context context, Uri contactUri) {
        String[] projection = new String[]{
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
        };
        try (Cursor c = context.getContentResolver().query(contactUri, projection, null, null, null)) {
            if (c != null && c.moveToFirst()) {
                int nameIdx = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME);
                int numIdx = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER);
                String name = nameIdx >= 0 ? c.getString(nameIdx) : "";
                String num = numIdx >= 0 ? c.getString(numIdx) : "";
                if (num != null && !num.trim().isEmpty()) {
                    String finalName = (name == null || name.trim().isEmpty()) ? num.trim() : name.trim();
                    return new PickedContact(finalName, num.trim());
                }
            }
        } catch (Exception ignored) {}
        return null;
    }

    @SuppressWarnings("deprecation")
    private static SmsManager getSmsManager(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return context.getSystemService(SmsManager.class);
        }
        return SmsManager.getDefault();
    }

    public static String sanitizePhoneNumber(String raw) {
        if (raw == null) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (Character.isDigit(ch) || ch == '+') {
                sb.append(ch);
            }
        }
        return sb.toString();
    }
}
