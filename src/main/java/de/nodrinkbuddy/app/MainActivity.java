package de.nodrinkbuddy.app;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.provider.Settings;
import android.text.InputType;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import de.nodrinkbuddy.app.data.AppDatabaseHelper;
import de.nodrinkbuddy.app.data.AppPreferences;
import de.nodrinkbuddy.app.data.CsvExporter;
import de.nodrinkbuddy.app.data.CsvImporter;
import de.nodrinkbuddy.app.data.DrinkCategory;
import de.nodrinkbuddy.app.data.Models;
import de.nodrinkbuddy.app.domain.BuddyOrderHelper;
import de.nodrinkbuddy.app.domain.DiaryStatsCalculator;
import de.nodrinkbuddy.app.domain.QuickAmountHelper;
import de.nodrinkbuddy.app.ui.BuddyTelephonyHelper;
import de.nodrinkbuddy.app.ui.ReminderScheduler;
import de.nodrinkbuddy.app.ui.UiKit;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

public class MainActivity extends Activity {
    private static final int REQ_CALL_PERMISSION = 101;
    private static final int REQ_NOTIFICATION_PERMISSION = 104;
    private static final int REQ_PICK_CONTACT = 201;
    private static final int REQ_SAVE_CSV = 202;
    private static final int REQ_IMPORT_CSV = 203;

    private static final Locale GERMAN = Locale.GERMANY;
    private static final DateTimeFormatter SHORT_DATE_FMT = DateTimeFormatter.ofPattern("d. MMM yyyy", GERMAN);
    private static final DateTimeFormatter DIARY_DATE_FMT = DateTimeFormatter.ofPattern("EEE, d. MMM yyyy", GERMAN);
    private static final DateTimeFormatter MONTH_YEAR_FMT = DateTimeFormatter.ofPattern("MMMM yyyy", GERMAN);
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("HH:mm", GERMAN);
    private static final String[] WEEKDAY_HEADERS = new String[]{"Mo", "Di", "Mi", "Do", "Fr", "Sa", "So"};

    private enum Tab {
        TODAY, DIARY, OPTIONS
    }

    private enum OptionCategory {
        BUDDIES,
        DRINKS,
        REMINDER,
        BACKUP,
        SYSTEM
    }

    private AppDatabaseHelper db;
    private AppPreferences prefs;

    private Tab currentTab = Tab.TODAY;
    private LocalDate selectedDate = LocalDate.now();
    private YearMonth displayedCalendarMonth = YearMonth.now();
    private LocalDate highlightedDiaryDate = null;
    private final Set<LocalDate> expandedDiaryDates = new HashSet<>();
    private final Map<LocalDate, View> diaryDayViewMap = new HashMap<>();
    private final Set<OptionCategory> expandedOptionCategories = EnumSet.of(OptionCategory.BUDDIES);

    // Hybrid call follow-up state (fixed priority order, no auto-rotation)
    private int lastCalledBuddyIndex = -1;
    private String lastCalledBuddyName = null;
    private boolean awaitingCallReturn = false;
    private boolean showCallFollowUp = false;

    // Pending actions across runtime permission prompts
    private int pendingCallIndex = -1;
    private Models.Buddy pendingCallBuddy = null;
    private boolean pendingEnableReminder = false;

    // Root views
    private TextView topBarTitle;
    private LinearLayout contentContainer;
    private ScrollView contentScroll;
    private LinearLayout navBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        db = AppDatabaseHelper.getInstance(this);
        prefs = new AppPreferences(this);
        expandedDiaryDates.add(LocalDate.now());

        Models.AppSettings initial = prefs.loadSettings();
        if (initial.reminderEnabled && ReminderScheduler.hasNotificationPermission(this)) {
            ReminderScheduler.scheduleDailyReminder(this, initial.reminderHour, initial.reminderMinute);
        }

        buildRootLayout();
        renderCurrentTab();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (awaitingCallReturn) {
            awaitingCallReturn = false;
            showCallFollowUp = true;
            currentTab = Tab.TODAY;
            renderCurrentTab();
        } else if (currentTab == Tab.OPTIONS) {
            renderCurrentTab();
        }
    }

    private void buildRootLayout() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(UiKit.color(this, R.color.ndb_bg));
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
        ));

        // Top app bar
        LinearLayout topBar = new LinearLayout(this);
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setGravity(Gravity.CENTER);
        topBar.setBackgroundColor(UiKit.color(this, R.color.ndb_bg));
        topBar.setPadding(UiKit.dp(this, 16), UiKit.dp(this, 14), UiKit.dp(this, 16), UiKit.dp(this, 10));

        topBarTitle = UiKit.label(this, "No-Drink Buddy", 22f, UiKit.color(this, R.color.ndb_text_primary), true);
        topBar.addView(topBarTitle);
        root.addView(topBar);

        // Scrollable body
        contentScroll = new ScrollView(this);
        contentScroll.setFillViewport(true);
        LinearLayout.LayoutParams scrollLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f
        );
        contentScroll.setLayoutParams(scrollLp);

        contentContainer = new LinearLayout(this);
        contentContainer.setOrientation(LinearLayout.VERTICAL);
        int hPad = UiKit.dp(this, 16);
        contentContainer.setPadding(hPad, UiKit.dp(this, 6), hPad, UiKit.dp(this, 24));
        contentScroll.addView(contentContainer);
        root.addView(contentScroll);

        // Bottom divider + navigation bar
        View navDivider = new View(this);
        navDivider.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, UiKit.dp(this, 1)
        ));
        navDivider.setBackgroundColor(UiKit.color(this, R.color.ndb_outline));
        root.addView(navDivider);

        navBar = new LinearLayout(this);
        navBar.setOrientation(LinearLayout.HORIZONTAL);
        navBar.setBackgroundColor(UiKit.color(this, R.color.ndb_nav_bg));
        navBar.setPadding(UiKit.dp(this, 8), UiKit.dp(this, 10), UiKit.dp(this, 8), UiKit.dp(this, 10));
        root.addView(navBar);

        // Handle Android 15+ edge-to-edge system bars cleanly
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            int topInset;
            int bottomInset;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                android.graphics.Insets sys = insets.getInsets(WindowInsets.Type.systemBars());
                topInset = sys.top;
                bottomInset = sys.bottom;
            } else {
                @SuppressWarnings("deprecation")
                int t = insets.getSystemWindowInsetTop();
                @SuppressWarnings("deprecation")
                int b = insets.getSystemWindowInsetBottom();
                topInset = t;
                bottomInset = b;
            }
            topBar.setPadding(
                    UiKit.dp(this, 16),
                    topInset + UiKit.dp(this, 12),
                    UiKit.dp(this, 16),
                    UiKit.dp(this, 10)
            );
            navBar.setPadding(
                    UiKit.dp(this, 8),
                    UiKit.dp(this, 10),
                    UiKit.dp(this, 8),
                    bottomInset + UiKit.dp(this, 10)
            );
            return insets;
        });

        setContentView(root);
    }

    private void renderNavBar() {
        navBar.removeAllViews();
        navBar.addView(buildNavItem(Tab.TODAY, "Heute", R.drawable.ic_home));
        navBar.addView(buildNavItem(Tab.DIARY, "Tagebuch", R.drawable.ic_diary));
        navBar.addView(buildNavItem(Tab.OPTIONS, "Optionen", R.drawable.ic_options));
    }

    private View buildNavItem(Tab tab, String title, int iconRes) {
        boolean selected = (tab == currentTab);
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.VERTICAL);
        item.setGravity(Gravity.CENTER_HORIZONTAL);
        item.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        item.setPadding(UiKit.dp(this, 4), UiKit.dp(this, 4), UiKit.dp(this, 4), UiKit.dp(this, 4));
        item.setClickable(true);
        item.setFocusable(true);
        item.setOnClickListener(v -> {
            if (currentTab != tab) {
                currentTab = tab;
                renderCurrentTab();
                contentScroll.scrollTo(0, 0);
            }
        });

        FrameLayout pill = new FrameLayout(this);
        LinearLayout.LayoutParams pillLp = new LinearLayout.LayoutParams(UiKit.dp(this, 64), UiKit.dp(this, 34));
        pillLp.gravity = Gravity.CENTER_HORIZONTAL;
        pill.setLayoutParams(pillLp);
        if (selected) {
            pill.setBackground(UiKit.roundedBox(
                    this, UiKit.color(this, R.color.ndb_primary_container), 0, 0, 17
            ));
        }

        ImageView icon = new ImageView(this);
        icon.setImageResource(iconRes);
        icon.setColorFilter(
                selected ? UiKit.color(this, R.color.ndb_primary) : UiKit.color(this, R.color.ndb_text_secondary),
                PorterDuff.Mode.SRC_IN
        );
        FrameLayout.LayoutParams iconLp = new FrameLayout.LayoutParams(UiKit.dp(this, 24), UiKit.dp(this, 24));
        iconLp.gravity = Gravity.CENTER;
        pill.addView(icon, iconLp);
        item.addView(pill);

        TextView lbl = UiKit.label(
                this,
                title,
                14f,
                selected ? UiKit.color(this, R.color.ndb_primary) : UiKit.color(this, R.color.ndb_text_secondary),
                selected
        );
        LinearLayout.LayoutParams lblLp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        lbl.setLayoutParams(lblLp);
        lbl.setGravity(Gravity.CENTER_HORIZONTAL);
        lbl.setTextAlignment(View.TEXT_ALIGNMENT_CENTER);
        lbl.setPadding(0, UiKit.dp(this, 4), 0, 0);
        item.addView(lbl);
        return item;
    }

    private void renderCurrentTab() {
        renderNavBar();
        contentContainer.removeAllViews();

        switch (currentTab) {
            case TODAY:
                topBarTitle.setText("No-Drink Buddy");
                renderTodayScreen();
                break;
            case DIARY:
                topBarTitle.setText("Tagebuch");
                renderDiaryScreen();
                break;
            case OPTIONS:
                topBarTitle.setText("Optionen");
                renderOptionsScreen();
                break;
        }
    }

    // =========================================================================
    // TAB 1: HEUTE (BUDDY-KNOPF + GAMIFIKATION + SCHNELLERFASSUNG)
    // =========================================================================

    private void renderTodayScreen() {
        List<Models.DrinkEntry> allEntries = db.getAllDrinkEntries();
        List<Models.Buddy> buddies = db.getAllBuddiesOrdered();
        Models.AppSettings settings = prefs.loadSettings();
        int buddyContactCount = db.getBuddyContactCount();
        LocalDate today = LocalDate.now();

        DiaryStatsCalculator.GamificationStats stats = DiaryStatsCalculator.calculate(
                allEntries, settings.firstTrackingDate, today, buddyContactCount
        );

        // 1. Big No-Drink Buddy Hero / Hybrid Follow-Up
        contentContainer.addView(buildBuddyHeroSection(buddies, settings));
        contentContainer.addView(UiKit.spacer(this, 16));

        // 2. Minimalist Gamification Card (with selectable 7-day strip)
        contentContainer.addView(buildGamificationCard(stats));
        contentContainer.addView(UiKit.spacer(this, 18));

        // 3. Date selector (default: Heute, synced with 7-day strip)
        contentContainer.addView(buildDateSelectorBar(today));
        contentContainer.addView(UiKit.spacer(this, 10));

        // 4. Selected day entries & summary banner
        String selectedIso = selectedDate.toString();
        List<Models.DrinkEntry> dayEntries = new ArrayList<>();
        int totalMl = 0;
        double totalPure = 0.0;
        for (Models.DrinkEntry e : allEntries) {
            if (selectedIso.equals(e.dateIso)) {
                dayEntries.add(e);
                totalMl += e.volumeMl;
                totalPure += e.getPureAlcoholGrams();
            }
        }
        totalPure = DrinkCategory.roundToOneDecimal(totalPure);

        contentContainer.addView(buildDaySummaryBanner(selectedDate.equals(today), totalMl, totalPure, !dayEntries.isEmpty()));
        contentContainer.addView(UiKit.spacer(this, 12));

        // 5. Dynamic customizable quick-add cards per category
        for (DrinkCategory cat : DrinkCategory.values()) {
            int catMl = 0;
            double catPure = 0.0;
            for (Models.DrinkEntry e : dayEntries) {
                if (e.category == cat) {
                    catMl += e.volumeMl;
                    catPure += e.getPureAlcoholGrams();
                }
            }
            contentContainer.addView(buildDrinkQuickAddCard(
                    cat,
                    settings.abvFor(cat),
                    settings.quickAmountsFor(cat),
                    catMl,
                    DrinkCategory.roundToOneDecimal(catPure)
            ));
            contentContainer.addView(UiKit.spacer(this, 12));
        }
    }

    private View buildBuddyHeroSection(List<Models.Buddy> buddies, Models.AppSettings settings) {
        LinearLayout wrapper = new LinearLayout(this);
        wrapper.setOrientation(LinearLayout.VERTICAL);

        // Hybrid follow-up card right after returning from a buddy phone call
        if (showCallFollowUp && !buddies.isEmpty() && lastCalledBuddyName != null) {
            int nextIndex = lastCalledBuddyIndex + 1;
            Models.Buddy nextBuddy = (nextIndex >= 0 && nextIndex < buddies.size()) ? buddies.get(nextIndex) : null;

            LinearLayout followCard = UiKit.card(
                    this,
                    UiKit.color(this, R.color.ndb_buddy_container),
                    UiKit.color(this, R.color.ndb_buddy),
                    22
            );

            followCard.addView(UiKit.label(
                    this,
                    lastCalledBuddyName + " nicht erreicht?",
                    19f,
                    UiKit.color(this, R.color.ndb_on_buddy_container),
                    true
            ));
            followCard.addView(UiKit.spacer(this, 6));
            followCard.addView(UiKit.label(
                    this,
                    nextBuddy != null
                            ? "Ruf direkt deinen nächsten Buddy an oder sende allen eine Nachricht."
                            : "Du hast alle Buddies durchprobiert. Sende jetzt allen eine Nachricht.",
                    15f,
                    UiKit.color(this, R.color.ndb_on_buddy_container),
                    false
            ));
            followCard.addView(UiKit.spacer(this, 14));

            if (nextBuddy != null) {
                TextView nextCallBtn = UiKit.pillButton(
                        this,
                        "Weiter: " + nextBuddy.name + " (#" + (nextIndex + 1) + ") anrufen",
                        UiKit.color(this, R.color.ndb_buddy),
                        UiKit.color(this, R.color.ndb_on_buddy),
                        0, 0, 16, 56,
                        v -> initiateBuddyCall(nextIndex, nextBuddy)
                );
                nextCallBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f);
                followCard.addView(nextCallBtn);
                followCard.addView(UiKit.spacer(this, 10));
            }

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);

            TextView smsBtn = UiKit.pillButton(
                    this,
                    "Nachricht senden",
                    nextBuddy == null ? UiKit.color(this, R.color.ndb_buddy) : UiKit.color(this, R.color.ndb_surface),
                    nextBuddy == null ? UiKit.color(this, R.color.ndb_on_buddy) : UiKit.color(this, R.color.ndb_text_primary),
                    UiKit.color(this, R.color.ndb_buddy),
                    nextBuddy == null ? 0 : 1,
                    14,
                    50,
                    v -> showSmsConfirmDialog(buddies, settings.smsTemplate)
            );
            smsBtn.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.2f));
            row.addView(smsBtn);
            row.addView(UiKit.hSpacer(this, 8));

            TextView doneBtn = UiKit.pillButton(
                    this,
                    "Erreicht / Fertig",
                    UiKit.color(this, R.color.ndb_surface),
                    UiKit.color(this, R.color.ndb_on_buddy_container),
                    UiKit.color(this, R.color.ndb_outline), 1, 14, 50,
                    v -> {
                        showCallFollowUp = false;
                        lastCalledBuddyIndex = -1;
                        lastCalledBuddyName = null;
                        renderCurrentTab();
                    }
            );
            doneBtn.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            row.addView(doneBtn);

            followCard.addView(row);
            wrapper.addView(followCard);
            return wrapper;
        }

        // Big Hero Call Button (Deep Blue)
        Models.Buddy firstBuddy = buddies.isEmpty() ? null : buddies.get(0);

        LinearLayout heroBtn = new LinearLayout(this);
        heroBtn.setOrientation(LinearLayout.HORIZONTAL);
        heroBtn.setGravity(Gravity.CENTER_VERTICAL);
        heroBtn.setMinimumHeight(UiKit.dp(this, 96));
        int pH = UiKit.dp(this, 18);
        int pV = UiKit.dp(this, 16);
        heroBtn.setPadding(pH, pV, pH, pV);
        heroBtn.setBackground(UiKit.rippleRounded(
                this,
                UiKit.color(this, R.color.ndb_buddy),
                0, 0, 24
        ));
        heroBtn.setElevation(UiKit.dp(this, 3));
        heroBtn.setClickable(true);
        heroBtn.setFocusable(true);
        heroBtn.setOnClickListener(v -> {
            v.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS);
            if (firstBuddy != null) {
                initiateBuddyCall(0, firstBuddy);
            } else {
                expandedOptionCategories.add(OptionCategory.BUDDIES);
                currentTab = Tab.OPTIONS;
                renderCurrentTab();
                Toast.makeText(this, "Bitte zuerst mindestens einen No-Drink Buddy anlegen.", Toast.LENGTH_SHORT).show();
            }
        });

        FrameLayout iconCircle = new FrameLayout(this);
        LinearLayout.LayoutParams circleLp = new LinearLayout.LayoutParams(UiKit.dp(this, 54), UiKit.dp(this, 54));
        iconCircle.setLayoutParams(circleLp);
        iconCircle.setBackground(UiKit.circle(this, Color.argb(52, 255, 255, 255), 0, 0));

        ImageView phoneIv = new ImageView(this);
        phoneIv.setImageResource(R.drawable.ic_phone);
        phoneIv.setColorFilter(UiKit.color(this, R.color.ndb_on_buddy), PorterDuff.Mode.SRC_IN);
        FrameLayout.LayoutParams pIvLp = new FrameLayout.LayoutParams(UiKit.dp(this, 30), UiKit.dp(this, 30));
        pIvLp.gravity = Gravity.CENTER;
        iconCircle.addView(phoneIv, pIvLp);
        heroBtn.addView(iconCircle);
        heroBtn.addView(UiKit.hSpacer(this, 16));

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        textCol.addView(UiKit.label(this, "No-Drink Buddy anrufen", 20f, UiKit.color(this, R.color.ndb_on_buddy), true));

        String subText;
        if (firstBuddy != null) {
            String extra = buddies.size() > 1 ? " (+" + (buddies.size() - 1) + " weitere)" : "";
            subText = "Ruft direkt " + firstBuddy.name + " an" + extra;
        } else {
            subText = "Tippen, um deinen ersten Buddy einzurichten";
        }
        TextView subTv = UiKit.label(this, subText, 15f, UiKit.color(this, R.color.ndb_on_buddy), false);
        subTv.setPadding(0, UiKit.dp(this, 3), 0, 0);
        textCol.addView(subTv);
        heroBtn.addView(textCol);

        wrapper.addView(heroBtn);

        // Secondary Hybrid Button: Send message via SMS or any other app
        if (!buddies.isEmpty()) {
            wrapper.addView(UiKit.spacer(this, 10));
            LinearLayout smsBtn = new LinearLayout(this);
            smsBtn.setOrientation(LinearLayout.HORIZONTAL);
            smsBtn.setGravity(Gravity.CENTER);
            smsBtn.setMinimumHeight(UiKit.dp(this, 54));
            smsBtn.setPadding(UiKit.dp(this, 16), UiKit.dp(this, 12), UiKit.dp(this, 16), UiKit.dp(this, 12));
            smsBtn.setBackground(UiKit.rippleRounded(
                    this,
                    UiKit.color(this, R.color.ndb_surface),
                    UiKit.color(this, R.color.ndb_buddy),
                    1, 16
            ));
            smsBtn.setClickable(true);
            smsBtn.setFocusable(true);
            smsBtn.setOnClickListener(v -> showSmsConfirmDialog(buddies, settings.smsTemplate));

            ImageView smsIcon = new ImageView(this);
            smsIcon.setImageResource(R.drawable.ic_sms);
            smsIcon.setColorFilter(UiKit.color(this, R.color.ndb_buddy), PorterDuff.Mode.SRC_IN);
            smsIcon.setLayoutParams(new LinearLayout.LayoutParams(UiKit.dp(this, 22), UiKit.dp(this, 22)));
            smsBtn.addView(smsIcon);
            smsBtn.addView(UiKit.hSpacer(this, 10));

            String smsLabel = buddies.size() == 1
                    ? "Nachricht an " + buddies.get(0).name + " senden"
                    : "Nachricht an alle " + buddies.size() + " Buddies";
            smsBtn.addView(UiKit.label(this, smsLabel, 16f, UiKit.color(this, R.color.ndb_buddy), true));
            wrapper.addView(smsBtn);
        }

        return wrapper;
    }

    private View buildGamificationCard(DiaryStatsCalculator.GamificationStats stats) {
        LinearLayout card = UiKit.card(this);

        // Full-width calm header: only current dry streak & milestone status (no side-by-side badge collision)
        LinearLayout streakLine = new LinearLayout(this);
        streakLine.setOrientation(LinearLayout.HORIZONTAL);
        streakLine.setGravity(Gravity.BOTTOM);

        int streakColor = stats.currentDryStreakDays > 0
                ? UiKit.color(this, R.color.ndb_primary)
                : UiKit.color(this, R.color.ndb_text_secondary);
        streakLine.addView(UiKit.label(this, String.valueOf(stats.currentDryStreakDays), 40f, streakColor, true));
        streakLine.addView(UiKit.hSpacer(this, 10));
        TextView unitTv = UiKit.label(
                this,
                stats.currentDryStreakDays == 1 ? "Tag alkoholfrei" : "Tage alkoholfrei",
                18f,
                UiKit.color(this, R.color.ndb_text_primary),
                true
        );
        unitTv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        unitTv.setPadding(0, 0, 0, UiKit.dp(this, 6));
        streakLine.addView(unitTv);
        card.addView(streakLine);

        String subtitle;
        if (!stats.isTodayAlcoholFree) {
            subtitle = "Heute getrunken – morgen startet eine neue Serie";
        } else if (stats.achievedMilestone != null) {
            subtitle = "Geschafft: " + stats.achievedMilestone.title + " ohne Alkohol";
        } else {
            subtitle = "Heute bisher ohne Alkohol – guter Start";
        }
        card.addView(UiKit.label(this, subtitle, 15f, UiKit.color(this, R.color.ndb_text_secondary), false));
        card.addView(UiKit.spacer(this, 16));

        card.addView(UiKit.label(
                this,
                "Letzte 7 Tage (Tag antippen, um dort Getränke einzutragen):",
                13.5f,
                UiKit.color(this, R.color.ndb_text_secondary),
                false
        ));
        card.addView(UiKit.spacer(this, 8));

        // Selectable 7-day dot strip
        LinearLayout dotRow = new LinearLayout(this);
        dotRow.setOrientation(LinearLayout.HORIZONTAL);
        dotRow.setGravity(Gravity.CENTER);
        for (DiaryStatsCalculator.DayDot dot : stats.lastSevenDays) {
            boolean isSelected = dot.date.equals(selectedDate);

            LinearLayout col = new LinearLayout(this);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.CENTER_HORIZONTAL);
            col.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            col.setPadding(UiKit.dp(this, 2), UiKit.dp(this, 6), UiKit.dp(this, 2), UiKit.dp(this, 6));
            col.setClickable(true);
            col.setFocusable(true);
            col.setBackground(UiKit.rippleRounded(
                    this,
                    isSelected ? UiKit.color(this, R.color.ndb_primary_container) : Color.TRANSPARENT,
                    isSelected ? UiKit.color(this, R.color.ndb_primary) : Color.TRANSPARENT,
                    isSelected ? 2 : 0,
                    12
            ));
            col.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                selectedDate = dot.date;
                renderCurrentTab();
            });

            FrameLayout circleBox = new FrameLayout(this);
            LinearLayout.LayoutParams cLp = new LinearLayout.LayoutParams(UiKit.dp(this, 36), UiKit.dp(this, 36));
            cLp.gravity = Gravity.CENTER_HORIZONTAL;
            circleBox.setLayoutParams(cLp);

            int borderStroke = isSelected ? 2 : (dot.isToday ? 1 : 0);
            int borderColor = UiKit.color(this, R.color.ndb_text_primary);

            if (dot.state == DiaryStatsCalculator.DayTrackingState.ALCOHOL_FREE) {
                circleBox.setBackground(UiKit.circle(this, UiKit.color(this, R.color.ndb_primary), borderColor, borderStroke));
                ImageView check = new ImageView(this);
                check.setImageResource(R.drawable.ic_check);
                check.setColorFilter(UiKit.color(this, R.color.ndb_on_primary), PorterDuff.Mode.SRC_IN);
                FrameLayout.LayoutParams chkLp = new FrameLayout.LayoutParams(UiKit.dp(this, 20), UiKit.dp(this, 20));
                chkLp.gravity = Gravity.CENTER;
                circleBox.addView(check, chkLp);
            } else if (dot.state == DiaryStatsCalculator.DayTrackingState.DRANK) {
                circleBox.setBackground(UiKit.circle(this, UiKit.color(this, R.color.ndb_accent_container), borderColor, borderStroke));
                View innerDot = new View(this);
                FrameLayout.LayoutParams inLp = new FrameLayout.LayoutParams(UiKit.dp(this, 11), UiKit.dp(this, 11));
                inLp.gravity = Gravity.CENTER;
                innerDot.setBackground(UiKit.circle(this, UiKit.color(this, R.color.ndb_accent), 0, 0));
                circleBox.addView(innerDot, inLp);
            } else {
                circleBox.setBackground(UiKit.circle(this, UiKit.color(this, R.color.ndb_surface_variant), borderColor, borderStroke));
            }
            col.addView(circleBox);

            String dayLabel = dot.isToday
                    ? "Heute"
                    : dot.date.getDayOfWeek().getDisplayName(TextStyle.SHORT, GERMAN).substring(0, 2);
            TextView dayTv = UiKit.label(
                    this,
                    dayLabel,
                    13f,
                    (isSelected || dot.isToday)
                            ? UiKit.color(this, R.color.ndb_text_primary)
                            : UiKit.color(this, R.color.ndb_text_secondary),
                    isSelected || dot.isToday
            );
            dayTv.setGravity(Gravity.CENTER_HORIZONTAL);
            dayTv.setPadding(0, UiKit.dp(this, 4), 0, 0);
            col.addView(dayTv);
            dotRow.addView(col);
        }
        card.addView(dotRow);

        // Next milestone progress bar
        if (stats.nextMilestone != null) {
            card.addView(UiKit.spacer(this, 14));
            LinearLayout mRow = new LinearLayout(this);
            mRow.setOrientation(LinearLayout.HORIZONTAL);
            TextView mLeft = UiKit.label(
                    this,
                    "Nächstes Ziel: " + stats.nextMilestone.title + " ohne Alkohol",
                    14f,
                    UiKit.color(this, R.color.ndb_text_secondary),
                    false
            );
            mLeft.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            mRow.addView(mLeft);

            mRow.addView(UiKit.hSpacer(this, 8));
            String rem = stats.daysToNextMilestone == 1 ? "noch 1 Tag" : "noch " + stats.daysToNextMilestone + " Tage";
            mRow.addView(UiKit.label(this, rem, 14f, UiKit.color(this, R.color.ndb_primary), true));
            card.addView(mRow);
            card.addView(UiKit.spacer(this, 7));

            LinearLayout track = new LinearLayout(this);
            track.setOrientation(LinearLayout.HORIZONTAL);
            track.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, UiKit.dp(this, 10)
            ));
            track.setBackground(UiKit.roundedBox(this, UiKit.color(this, R.color.ndb_surface_variant), 0, 0, 5));

            float fillWeight = Math.max(0.04f, stats.progressToNextMilestone);
            float emptyWeight = Math.max(0.0f, 1.0f - fillWeight);
            View fill = new View(this);
            fill.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, fillWeight));
            fill.setBackground(UiKit.roundedBox(this, UiKit.color(this, R.color.ndb_primary), 0, 0, 5));
            track.addView(fill);
            if (emptyWeight > 0f) {
                View empty = new View(this);
                empty.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.MATCH_PARENT, emptyWeight));
                track.addView(empty);
            }
            card.addView(track);
        }

        card.addView(UiKit.divider(this));

        // Proposal B: clean stacked summary rows below (zero crowding at any font size)
        String longestValue = stats.longestDryStreakDays
                + (stats.longestDryStreakDays == 1 ? " Tag" : " Tage");
        card.addView(buildStatListRow("Längste Serie", longestValue, true));
        card.addView(UiKit.spacer(this, 8));
        card.addView(buildStatListRow(
                "Letzte 30 Tage",
                stats.dryDaysLast30 + " von " + stats.trackedDaysLast30 + " alkoholfrei",
                true
        ));
        card.addView(UiKit.spacer(this, 8));
        card.addView(buildStatListRow(
                "Buddy kontaktiert",
                stats.buddyContactCount + "-mal",
                false
        ));

        return card;
    }

    private View buildStatListRow(String label, String value, boolean highlightPrimary) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView left = UiKit.label(this, label, 15f, UiKit.color(this, R.color.ndb_text_secondary), false);
        left.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(left);
        row.addView(UiKit.hSpacer(this, 10));

        TextView right = UiKit.label(
                this,
                value,
                15.5f,
                highlightPrimary ? UiKit.color(this, R.color.ndb_primary) : UiKit.color(this, R.color.ndb_text_primary),
                true
        );
        right.setGravity(Gravity.END);
        row.addView(right);
        return row;
    }

    private View buildDateSelectorBar(LocalDate today) {
        boolean isToday = selectedDate.equals(today);
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);

        TextView prevBtn = UiKit.pillButton(
                this, "‹",
                UiKit.color(this, R.color.ndb_surface),
                UiKit.color(this, R.color.ndb_text_primary),
                UiKit.color(this, R.color.ndb_outline), 2, 14, 48,
                v -> {
                    selectedDate = selectedDate.minusDays(1);
                    renderCurrentTab();
                }
        );
        prevBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f);
        prevBtn.setLayoutParams(new LinearLayout.LayoutParams(UiKit.dp(this, 52), LinearLayout.LayoutParams.WRAP_CONTENT));
        row.addView(prevBtn);

        String title;
        if (selectedDate.equals(today)) {
            title = "Heute, " + selectedDate.format(SHORT_DATE_FMT);
        } else if (selectedDate.equals(today.minusDays(1))) {
            title = "Gestern, " + selectedDate.format(SHORT_DATE_FMT);
        } else {
            title = selectedDate.format(SHORT_DATE_FMT);
        }

        TextView dateBtn = UiKit.pillButton(
                this,
                title,
                Color.TRANSPARENT,
                UiKit.color(this, R.color.ndb_text_primary),
                0, 0, 12, 48,
                v -> openDatePicker(today)
        );
        dateBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        dateBtn.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(dateBtn);

        if (!isToday) {
            TextView todayChip = UiKit.pillButton(
                    this, "Heute",
                    UiKit.color(this, R.color.ndb_primary_container),
                    UiKit.color(this, R.color.ndb_on_primary_container),
                    UiKit.color(this, R.color.ndb_primary), 1, 12, 44,
                    v -> {
                        selectedDate = LocalDate.now();
                        renderCurrentTab();
                    }
            );
            todayChip.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            row.addView(todayChip);
            row.addView(UiKit.hSpacer(this, 6));
        }

        TextView nextBtn = UiKit.pillButton(
                this, "›",
                UiKit.color(this, R.color.ndb_surface),
                isToday ? UiKit.color(this, R.color.ndb_outline) : UiKit.color(this, R.color.ndb_text_primary),
                UiKit.color(this, R.color.ndb_outline), 2, 14, 48,
                v -> {
                    if (!selectedDate.equals(today)) {
                        LocalDate next = selectedDate.plusDays(1);
                        if (!next.isAfter(today)) {
                            selectedDate = next;
                            renderCurrentTab();
                        }
                    }
                }
        );
        nextBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f);
        nextBtn.setEnabled(!isToday);
        nextBtn.setLayoutParams(new LinearLayout.LayoutParams(UiKit.dp(this, 52), LinearLayout.LayoutParams.WRAP_CONTENT));
        row.addView(nextBtn);

        return row;
    }

    private void openDatePicker(LocalDate today) {
        DatePickerDialog dlg = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    LocalDate picked = LocalDate.of(year, month + 1, dayOfMonth);
                    selectedDate = picked.isAfter(today) ? today : picked;
                    renderCurrentTab();
                },
                selectedDate.getYear(),
                selectedDate.getMonthValue() - 1,
                selectedDate.getDayOfMonth()
        );
        dlg.getDatePicker().setMaxDate(System.currentTimeMillis());
        dlg.show();
    }

    private View buildDaySummaryBanner(boolean isToday, int totalMl, double totalPure, boolean canUndo) {
        boolean isFree = (totalMl == 0);
        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);
        bar.setGravity(Gravity.CENTER_VERTICAL);
        bar.setPadding(UiKit.dp(this, 16), UiKit.dp(this, 12), UiKit.dp(this, 16), UiKit.dp(this, 12));
        bar.setBackground(UiKit.roundedBox(
                this,
                isFree ? UiKit.color(this, R.color.ndb_primary_container) : UiKit.color(this, R.color.ndb_surface_variant),
                isFree ? UiKit.color(this, R.color.ndb_primary) : UiKit.color(this, R.color.ndb_outline),
                1, 16
        ));

        String text = isFree
                ? (isToday ? "✓  Heute bisher alkoholfrei" : "✓  Alkoholfreier Tag")
                : (isToday ? "Heute eingetragen: " : "Eingetragen: ") + totalMl + " ml";
        TextView tv = UiKit.label(
                this,
                text,
                16f,
                isFree ? UiKit.color(this, R.color.ndb_on_primary_container) : UiKit.color(this, R.color.ndb_text_primary),
                true
        );
        tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        bar.addView(tv);

        if (canUndo) {
            bar.addView(UiKit.hSpacer(this, 8));
            TextView undoBtn = UiKit.pillButton(
                    this, "Rückgängig",
                    UiKit.color(this, R.color.ndb_surface),
                    UiKit.color(this, R.color.ndb_primary),
                    UiKit.color(this, R.color.ndb_primary), 1, 12, 42,
                    v -> {
                        Models.DrinkEntry latest = db.getLatestDrinkForDate(selectedDate.toString());
                        if (latest != null) {
                            db.deleteDrinkEntry(latest.id);
                            Toast.makeText(
                                    this,
                                    latest.volumeMl + " ml " + latest.category.getDisplayName() + " entfernt",
                                    Toast.LENGTH_SHORT
                            ).show();
                            renderCurrentTab();
                        }
                    }
            );
            undoBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
            bar.addView(undoBtn);
        }

        return bar;
    }

    private View buildDrinkQuickAddCard(
            DrinkCategory cat,
            double abvPercent,
            List<Integer> quickAmountsMl,
            int totalMl,
            double totalPure
    ) {
        LinearLayout card = UiKit.card(this);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView catTv = UiKit.label(this, cat.getDisplayName(), 19f, UiKit.color(this, R.color.ndb_text_primary), true);
        catTv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(catTv);

        String sumText = totalMl + " ml";
        header.addView(UiKit.label(
                this,
                sumText,
                16.5f,
                totalMl > 0 ? UiKit.color(this, R.color.ndb_accent) : UiKit.color(this, R.color.ndb_text_secondary),
                totalMl > 0
        ));
        card.addView(header);
        card.addView(UiKit.spacer(this, 12));

        // Dynamic 2-column senior-friendly grid for any number of customized quick amounts
        for (int i = 0; i < quickAmountsMl.size(); i += 2) {
            if (i > 0) card.addView(UiKit.spacer(this, 10));
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.addView(buildSingleQuickAddBtn(cat, abvPercent, quickAmountsMl.get(i)));
            if (i + 1 < quickAmountsMl.size()) {
                row.addView(UiKit.hSpacer(this, 10));
                row.addView(buildSingleQuickAddBtn(cat, abvPercent, quickAmountsMl.get(i + 1)));
            }
            card.addView(row);
        }

        return card;
    }

    private TextView buildSingleQuickAddBtn(DrinkCategory cat, double abvPercent, int ml) {
        TextView btn = UiKit.pillButton(
                this,
                "+ " + ml + " ml",
                UiKit.color(this, R.color.ndb_surface_variant),
                UiKit.color(this, R.color.ndb_text_primary),
                UiKit.color(this, R.color.ndb_outline), 1, 14, 52,
                v -> {
                    v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                    prefs.ensureFirstTrackingDateNotAfter(selectedDate);
                    db.insertDrinkEntry(
                            selectedDate.toString(),
                            System.currentTimeMillis(),
                            cat,
                            ml,
                            abvPercent
                    );
                    Toast.makeText(
                            this,
                            "+" + ml + " ml " + cat.getDisplayName() + " eingetragen",
                            Toast.LENGTH_SHORT
                    ).show();
                    renderCurrentTab();
                }
        );
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16.5f);
        btn.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        return btn;
    }

    // =========================================================================
    // TAB 2: TAGEBUCH (MONATSKALENDER MIT KLICK-SCROLL + CHRONOLOGISCHE LISTE)
    // =========================================================================

    private void renderDiaryScreen() {
        List<Models.DrinkEntry> allEntries = db.getAllDrinkEntries();
        Models.AppSettings settings = prefs.loadSettings();
        LocalDate today = LocalDate.now();
        int buddyCount = db.getBuddyContactCount();

        DiaryStatsCalculator.GamificationStats stats = DiaryStatsCalculator.calculate(
                allEntries, settings.firstTrackingDate, today, buddyCount
        );
        List<DiaryStatsCalculator.DiaryDaySummary> summaries = DiaryStatsCalculator.buildDaySummaries(
                allEntries, settings.firstTrackingDate, today
        );

        Map<LocalDate, DiaryStatsCalculator.DiaryDaySummary> summaryByDate = new HashMap<>();
        for (DiaryStatsCalculator.DiaryDaySummary s : summaries) {
            summaryByDate.put(s.date, s);
        }

        // 1. Monthly Calendar Overview (color-marked days, tap scrolls down to that day)
        contentContainer.addView(buildDiaryMonthlyCalendar(today, summaryByDate));
        contentContainer.addView(UiKit.spacer(this, 14));

        // 2. 30-day dry-day summary + 7-day pure alcohol & explicit weekly comparison
        LinearLayout statsBox = UiKit.card(this);

        statsBox.addView(UiKit.label(
                this,
                "Alkoholfrei (letzte 30 Tage)",
                14f,
                UiKit.color(this, R.color.ndb_text_secondary),
                false
        ));
        statsBox.addView(UiKit.label(
                this,
                stats.dryDaysLast30 + " von " + stats.trackedDaysLast30 + " Tagen",
                17.5f,
                UiKit.color(this, R.color.ndb_primary),
                true
        ));

        statsBox.addView(UiKit.divider(this));

        statsBox.addView(UiKit.label(
                this,
                "Letzte 7 Tage",
                14f,
                UiKit.color(this, R.color.ndb_text_secondary),
                false
        ));
        statsBox.addView(UiKit.label(
                this,
                String.format(GERMAN, "%.1f g Reinalkohol", stats.current7DaysAlcoholGrams),
                17.5f,
                UiKit.color(this, R.color.ndb_text_primary),
                true
        ));

        if (stats.weeklyChangePercent != null) {
            int delta = stats.weeklyChangePercent;
            String deltaText;
            int deltaColor;
            if (delta < 0) {
                deltaText = Math.abs(delta) + " % weniger als in der Vorwoche";
                deltaColor = UiKit.color(this, R.color.ndb_primary);
            } else if (delta > 0) {
                deltaText = delta + " % mehr als in der Vorwoche";
                deltaColor = UiKit.color(this, R.color.ndb_accent);
            } else {
                deltaText = "Genauso viel wie in der Vorwoche";
                deltaColor = UiKit.color(this, R.color.ndb_text_secondary);
            }
            statsBox.addView(UiKit.spacer(this, 3));
            statsBox.addView(UiKit.label(this, deltaText, 14.5f, deltaColor, true));
        }

        contentContainer.addView(statsBox);
        contentContainer.addView(UiKit.spacer(this, 14));

        // 3. Chronological day cards (indexed by date for click-to-scroll from calendar)
        diaryDayViewMap.clear();
        for (DiaryStatsCalculator.DiaryDaySummary summary : summaries) {
            View dayCard = buildDiaryDayCard(
                    summary,
                    summary.date.equals(today),
                    summary.date.equals(highlightedDiaryDate)
            );
            diaryDayViewMap.put(summary.date, dayCard);
            contentContainer.addView(dayCard);
            contentContainer.addView(UiKit.spacer(this, 12));
        }
    }

    private View buildDiaryMonthlyCalendar(
            LocalDate today,
            Map<LocalDate, DiaryStatsCalculator.DiaryDaySummary> summaryByDate
    ) {
        YearMonth currentMonth = YearMonth.from(today);
        if (displayedCalendarMonth.isAfter(currentMonth)) {
            displayedCalendarMonth = currentMonth;
        }
        boolean isCurrentMonth = displayedCalendarMonth.equals(currentMonth);

        LinearLayout card = UiKit.card(this);

        // Month switcher header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView prevMonthBtn = UiKit.pillButton(
                this, "‹",
                UiKit.color(this, R.color.ndb_surface_variant),
                UiKit.color(this, R.color.ndb_text_primary),
                UiKit.color(this, R.color.ndb_outline), 1, 12, 44,
                v -> {
                    displayedCalendarMonth = displayedCalendarMonth.minusMonths(1);
                    renderCurrentTab();
                }
        );
        prevMonthBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        prevMonthBtn.setLayoutParams(new LinearLayout.LayoutParams(UiKit.dp(this, 48), LinearLayout.LayoutParams.WRAP_CONTENT));
        header.addView(prevMonthBtn);

        TextView monthTitle = UiKit.label(
                this,
                displayedCalendarMonth.format(MONTH_YEAR_FMT),
                18f,
                UiKit.color(this, R.color.ndb_text_primary),
                true
        );
        monthTitle.setGravity(Gravity.CENTER);
        monthTitle.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(monthTitle);

        TextView nextMonthBtn = UiKit.pillButton(
                this, "›",
                UiKit.color(this, R.color.ndb_surface_variant),
                isCurrentMonth ? UiKit.color(this, R.color.ndb_outline) : UiKit.color(this, R.color.ndb_text_primary),
                UiKit.color(this, R.color.ndb_outline), 1, 12, 44,
                v -> {
                    if (!isCurrentMonth) {
                        displayedCalendarMonth = displayedCalendarMonth.plusMonths(1);
                        renderCurrentTab();
                    }
                }
        );
        nextMonthBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22f);
        nextMonthBtn.setEnabled(!isCurrentMonth);
        nextMonthBtn.setLayoutParams(new LinearLayout.LayoutParams(UiKit.dp(this, 48), LinearLayout.LayoutParams.WRAP_CONTENT));
        header.addView(nextMonthBtn);
        card.addView(header);
        card.addView(UiKit.spacer(this, 10));

        // Weekday row (Mo..So)
        LinearLayout weekdayRow = new LinearLayout(this);
        weekdayRow.setOrientation(LinearLayout.HORIZONTAL);
        for (String wd : WEEKDAY_HEADERS) {
            TextView tv = UiKit.label(this, wd, 13.5f, UiKit.color(this, R.color.ndb_text_secondary), true);
            tv.setGravity(Gravity.CENTER);
            tv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            weekdayRow.addView(tv);
        }
        card.addView(weekdayRow);
        card.addView(UiKit.spacer(this, 6));

        // Calendar grid rows (7 columns per week)
        List<LocalDate> cells = QuickAmountHelper.buildMondayFirstMonthGrid(displayedCalendarMonth);
        for (int rowStart = 0; rowStart < cells.size(); rowStart += 7) {
            LinearLayout weekRow = new LinearLayout(this);
            weekRow.setOrientation(LinearLayout.HORIZONTAL);
            weekRow.setPadding(0, UiKit.dp(this, 3), 0, UiKit.dp(this, 3));

            for (int col = 0; col < 7; col++) {
                LocalDate cellDate = cells.get(rowStart + col);
                FrameLayout cellWrap = new FrameLayout(this);
                cellWrap.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                cellWrap.setPadding(UiKit.dp(this, 2), UiKit.dp(this, 2), UiKit.dp(this, 2), UiKit.dp(this, 2));

                if (cellDate != null) {
                    DiaryStatsCalculator.DiaryDaySummary summary = summaryByDate.get(cellDate);
                    boolean isToday = cellDate.equals(today);
                    boolean isHighlighted = cellDate.equals(highlightedDiaryDate);

                    int bgColor;
                    int textColor;
                    int strokeColor;
                    int strokeDp;

                    if (summary != null && summary.isAlcoholFree()) {
                        bgColor = UiKit.color(this, R.color.ndb_primary);
                        textColor = UiKit.color(this, R.color.ndb_on_primary);
                        strokeColor = isHighlighted || isToday ? UiKit.color(this, R.color.ndb_text_primary) : Color.TRANSPARENT;
                        strokeDp = (isHighlighted || isToday) ? 2 : 0;
                    } else if (summary != null) {
                        bgColor = UiKit.color(this, R.color.ndb_accent_container);
                        textColor = UiKit.color(this, R.color.ndb_on_accent_container);
                        strokeColor = isHighlighted ? UiKit.color(this, R.color.ndb_text_primary) : UiKit.color(this, R.color.ndb_accent);
                        strokeDp = 2;
                    } else {
                        bgColor = Color.TRANSPARENT;
                        textColor = UiKit.color(this, R.color.ndb_text_secondary);
                        strokeColor = isToday ? UiKit.color(this, R.color.ndb_outline) : Color.TRANSPARENT;
                        strokeDp = isToday ? 1 : 0;
                    }

                    TextView dayCircle = new TextView(this);
                    dayCircle.setText(String.valueOf(cellDate.getDayOfMonth()));
                    dayCircle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
                    dayCircle.setGravity(Gravity.CENTER);
                    dayCircle.setTextColor(textColor);
                    if (summary != null || isToday) {
                        dayCircle.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
                    } else {
                        dayCircle.setAlpha(0.45f);
                    }

                    int sizePx = UiKit.dp(this, 38);
                    FrameLayout.LayoutParams dLp = new FrameLayout.LayoutParams(sizePx, sizePx);
                    dLp.gravity = Gravity.CENTER;
                    dayCircle.setLayoutParams(dLp);
                    dayCircle.setBackground(UiKit.circle(this, bgColor, strokeColor, strokeDp));

                    if (summary != null) {
                        dayCircle.setClickable(true);
                        dayCircle.setFocusable(true);
                        dayCircle.setOnClickListener(v -> {
                            v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP);
                            highlightedDiaryDate = cellDate;
                            if (!summary.isAlcoholFree()) {
                                expandedDiaryDates.add(cellDate);
                            }
                            renderCurrentTab();
                            scrollToDiaryDate(cellDate);
                        });
                    }
                    cellWrap.addView(dayCircle);
                }
                weekRow.addView(cellWrap);
            }
            card.addView(weekRow);
        }

        card.addView(UiKit.spacer(this, 8));

        // Compact legend + tap hint
        LinearLayout legendRow = new LinearLayout(this);
        legendRow.setOrientation(LinearLayout.HORIZONTAL);
        legendRow.setGravity(Gravity.CENTER_VERTICAL);

        legendRow.addView(buildLegendItem(UiKit.color(this, R.color.ndb_primary), 0, "Alkoholfrei"));
        legendRow.addView(UiKit.hSpacer(this, 16));
        legendRow.addView(buildLegendItem(
                UiKit.color(this, R.color.ndb_accent_container),
                UiKit.color(this, R.color.ndb_accent),
                "Getrunken"
        ));
        card.addView(legendRow);

        card.addView(UiKit.spacer(this, 4));
        card.addView(UiKit.label(
                this,
                "Tag antippen, um direkt zu diesem Tag in der Tagesliste zu wechseln.",
                13.5f,
                UiKit.color(this, R.color.ndb_text_secondary),
                false
        ));

        return card;
    }

    private View buildLegendItem(int fillColor, int strokeColor, String text) {
        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.HORIZONTAL);
        item.setGravity(Gravity.CENTER_VERTICAL);

        View dot = new View(this);
        dot.setLayoutParams(new LinearLayout.LayoutParams(UiKit.dp(this, 14), UiKit.dp(this, 14)));
        dot.setBackground(UiKit.circle(this, fillColor, strokeColor, strokeColor != 0 ? 2 : 0));
        item.addView(dot);
        item.addView(UiKit.hSpacer(this, 6));
        item.addView(UiKit.label(this, text, 13.5f, UiKit.color(this, R.color.ndb_text_secondary), true));
        return item;
    }

    private void scrollToDiaryDate(LocalDate targetDate) {
        contentScroll.post(() -> {
            View target = diaryDayViewMap.get(targetDate);
            if (target != null) {
                int targetY = Math.max(0, target.getTop() - UiKit.dp(this, 8));
                contentScroll.smoothScrollTo(0, targetY);
            }
        });
    }

    private View buildDiaryDayCard(
            DiaryStatsCalculator.DiaryDaySummary summary,
            boolean isToday,
            boolean isHighlighted
    ) {
        boolean free = summary.isAlcoholFree();
        boolean expanded = expandedDiaryDates.contains(summary.date);

        int bg = free ? UiKit.color(this, R.color.ndb_primary_container) : UiKit.color(this, R.color.ndb_surface);
        int stroke;
        if (isHighlighted) {
            stroke = UiKit.color(this, R.color.ndb_text_primary);
        } else if (free) {
            stroke = UiKit.color(this, R.color.ndb_primary);
        } else {
            stroke = UiKit.color(this, R.color.ndb_outline);
        }

        LinearLayout card = UiKit.card(this, bg, stroke, 18);
        if (isHighlighted) {
            card.setBackground(UiKit.roundedBox(this, bg, stroke, 2, 18));
        }
        if (!free) {
            card.setClickable(true);
            card.setFocusable(true);
            card.setOnClickListener(v -> {
                if (expanded) {
                    expandedDiaryDates.remove(summary.date);
                } else {
                    expandedDiaryDates.add(summary.date);
                }
                renderCurrentTab();
            });
        }

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        left.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        String dateTitle = (isToday ? "Heute · " : "") + summary.date.format(DIARY_DATE_FMT);
        left.addView(UiKit.label(
                this,
                dateTitle,
                16.5f,
                free ? UiKit.color(this, R.color.ndb_on_primary_container) : UiKit.color(this, R.color.ndb_text_primary),
                true
        ));

        if (free) {
            left.addView(UiKit.label(
                    this,
                    "✓  Alkoholfreier Tag",
                    15f,
                    UiKit.color(this, R.color.ndb_primary),
                    true
            ));
        } else {
            List<String> parts = new ArrayList<>();
            if (summary.beerMl > 0) parts.add("Bier " + summary.beerMl + " ml");
            if (summary.wineMl > 0) parts.add("Wein " + summary.wineMl + " ml");
            if (summary.spiritsMl > 0) parts.add("Spirituosen " + summary.spiritsMl + " ml");
            left.addView(UiKit.label(
                    this,
                    String.join(" · ", parts),
                    14.5f,
                    UiKit.color(this, R.color.ndb_text_secondary),
                    false
            ));
        }
        header.addView(left);

        if (!free) {
            LinearLayout right = new LinearLayout(this);
            right.setOrientation(LinearLayout.VERTICAL);
            right.setGravity(Gravity.END);
            right.addView(UiKit.label(this, summary.totalMl + " ml", 16.5f, UiKit.color(this, R.color.ndb_accent), true));
            right.addView(UiKit.label(
                    this,
                    String.format(GERMAN, "%.1f g", summary.totalPureAlcoholGrams) + (expanded ? "  ▲" : "  ▼"),
                    14f,
                    UiKit.color(this, R.color.ndb_text_secondary),
                    false
            ));
            header.addView(right);
        }
        card.addView(header);

        if (!free && expanded) {
            card.addView(UiKit.divider(this));
            for (Models.DrinkEntry entry : summary.entries) {
                LinearLayout entryRow = new LinearLayout(this);
                entryRow.setOrientation(LinearLayout.HORIZONTAL);
                entryRow.setGravity(Gravity.CENTER_VERTICAL);
                entryRow.setPadding(0, UiKit.dp(this, 6), 0, UiKit.dp(this, 6));

                String timeStr = Instant.ofEpochMilli(entry.timestampMillis)
                        .atZone(ZoneId.systemDefault())
                        .toLocalTime()
                        .format(TIME_FMT);
                String line = timeStr + " · " + entry.category.getDisplayName() + " · "
                        + entry.volumeMl + " ml ("
                        + String.format(GERMAN, "%.1f g", entry.getPureAlcoholGrams()) + ")";
                TextView lineTv = UiKit.label(this, line, 15f, UiKit.color(this, R.color.ndb_text_primary), false);
                lineTv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
                entryRow.addView(lineTv);
                entryRow.addView(UiKit.hSpacer(this, 8));

                TextView delBtn = UiKit.pillButton(
                        this, "Löschen",
                        UiKit.color(this, R.color.ndb_surface_variant),
                        UiKit.color(this, R.color.ndb_accent),
                        UiKit.color(this, R.color.ndb_outline), 1, 10, 40,
                        v -> confirmDeleteDrinkEntry(entry)
                );
                delBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
                entryRow.addView(delBtn);

                card.addView(entryRow);
            }
        }

        return card;
    }

    private void confirmDeleteDrinkEntry(Models.DrinkEntry entry) {
        new AlertDialog.Builder(this)
                .setTitle("Eintrag löschen?")
                .setMessage(entry.volumeMl + " ml " + entry.category.getDisplayName() + " wirklich aus dem Tagebuch entfernen?")
                .setPositiveButton("Löschen", (d, which) -> {
                    db.deleteDrinkEntry(entry.id);
                    Toast.makeText(this, "Eintrag gelöscht.", Toast.LENGTH_SHORT).show();
                    renderCurrentTab();
                })
                .setNegativeButton("Abbrechen", null)
                .show();
    }

    // =========================================================================
    // TAB 3: OPTIONEN (5 KLARE, AUFGERÄUMTE KATEGORIEN IN LOGISCHER REIHENFOLGE)
    // =========================================================================

    private void renderOptionsScreen() {
        List<Models.Buddy> buddies = db.getAllBuddiesOrdered();
        Models.AppSettings settings = prefs.loadSettings();

        // Kategorie 1: No-Drink Buddies & Hilfe-Nachricht
        String buddySummary = buddies.isEmpty()
                ? "Noch keine Buddies hinterlegt"
                : buddies.size() + (buddies.size() == 1 ? " Buddy · Haupt-Buddy: " : " Buddies · #1 ") + buddies.get(0).name;
        contentContainer.addView(buildOptionCategorySection(
                OptionCategory.BUDDIES,
                "1. No-Drink Buddies & Hilfe",
                buddySummary,
                () -> buildBuddiesAndMessageContent(buddies, settings)
        ));
        contentContainer.addView(UiKit.spacer(this, 12));

        // Kategorie 2: Tagebuch & Getränke (Mengen-Buttons & Alkoholgehalt)
        String drinksSummary = "Bier (" + settings.beerAmountsMl.size() + "), Wein ("
                + settings.wineAmountsMl.size() + "), Spirituosen (" + settings.spiritsAmountsMl.size() + ")";
        contentContainer.addView(buildOptionCategorySection(
                OptionCategory.DRINKS,
                "2. Getränke & Mengen-Buttons",
                drinksSummary,
                () -> buildDrinksAndAmountsContent(settings)
        ));
        contentContainer.addView(UiKit.spacer(this, 12));

        // Kategorie 3: Erinnerungen
        String reminderSummary = settings.reminderEnabled
                ? String.format(GERMAN, "Aktiv · Täglich um %02d:%02d Uhr", settings.reminderHour, settings.reminderMinute)
                : "Ausgeschaltet";
        contentContainer.addView(buildOptionCategorySection(
                OptionCategory.REMINDER,
                "3. Erinnerungen",
                reminderSummary,
                () -> buildDailyReminderContent(settings)
        ));
        contentContainer.addView(UiKit.spacer(this, 12));

        // Kategorie 4: Datensicherung (CSV Export & Import)
        contentContainer.addView(buildOptionCategorySection(
                OptionCategory.BACKUP,
                "4. Datensicherung (CSV)",
                "Tagebuch exportieren oder importieren",
                this::buildCsvBackupContent
        ));
        contentContainer.addView(UiKit.spacer(this, 12));

        // Kategorie 5: Darstellung & Berechtigungen
        int fontPercent = Math.round(getResources().getConfiguration().fontScale * 100f);
        boolean callOk = BuddyTelephonyHelper.hasCallPermission(this);
        String sysSummary = "Schrift " + fontPercent + " % · Telefon " + (callOk ? "aktiv" : "fehlt");
        contentContainer.addView(buildOptionCategorySection(
                OptionCategory.SYSTEM,
                "5. Darstellung & Berechtigungen",
                sysSummary,
                this::buildSystemAndPermissionsContent
        ));
    }

    private interface SectionContentBuilder {
        View build();
    }

    private View buildOptionCategorySection(
            OptionCategory category,
            String title,
            String summary,
            SectionContentBuilder contentBuilder
    ) {
        boolean expanded = expandedOptionCategories.contains(category);
        LinearLayout card = UiKit.card(this);

        // Tappable category header
        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setClickable(true);
        header.setFocusable(true);
        header.setOnClickListener(v -> {
            if (expanded) {
                expandedOptionCategories.remove(category);
            } else {
                expandedOptionCategories.add(category);
            }
            renderCurrentTab();
        });

        LinearLayout textCol = new LinearLayout(this);
        textCol.setOrientation(LinearLayout.VERTICAL);
        textCol.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        textCol.addView(UiKit.label(this, title, 18.5f, UiKit.color(this, R.color.ndb_text_primary), true));
        textCol.addView(UiKit.spacer(this, 3));
        textCol.addView(UiKit.label(this, summary, 14f, UiKit.color(this, R.color.ndb_text_secondary), false));
        header.addView(textCol);

        header.addView(UiKit.hSpacer(this, 8));
        header.addView(UiKit.label(
                this,
                expanded ? "▲" : "▼",
                16f,
                UiKit.color(this, R.color.ndb_primary),
                true
        ));

        card.addView(header);

        if (expanded) {
            card.addView(UiKit.divider(this));
            card.addView(contentBuilder.build());
        }

        return card;
    }

    // --- Kategorie 1 Inhalt: Buddies + Hilfe-Nachricht ---

    private View buildBuddiesAndMessageContent(List<Models.Buddy> buddies, Models.AppSettings settings) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        col.addView(UiKit.label(
                this,
                "Beim Tippen auf den Buddy-Knopf wird immer #1 zuerst angerufen. Mit ↑ und ↓ kannst du die Reihenfolge einfach tauschen.",
                14.5f,
                UiKit.color(this, R.color.ndb_text_secondary),
                false
        ));
        col.addView(UiKit.spacer(this, 12));

        LinearLayout addRow = new LinearLayout(this);
        addRow.setOrientation(LinearLayout.HORIZONTAL);
        TextView addManualBtn = UiKit.pillButton(
                this, "+ Selbst eingeben",
                UiKit.color(this, R.color.ndb_primary),
                UiKit.color(this, R.color.ndb_on_primary),
                0, 0, 14, 50,
                v -> showBuddyEditorDialog(null)
        );
        addManualBtn.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        addRow.addView(addManualBtn);
        addRow.addView(UiKit.hSpacer(this, 10));

        TextView addContactBtn = UiKit.pillButton(
                this, "Aus Kontakten",
                UiKit.color(this, R.color.ndb_primary_container),
                UiKit.color(this, R.color.ndb_on_primary_container),
                UiKit.color(this, R.color.ndb_primary), 1, 14, 50,
                v -> {
                    Intent pick = new Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI);
                    startActivityForResult(pick, REQ_PICK_CONTACT);
                }
        );
        addContactBtn.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        addRow.addView(addContactBtn);
        col.addView(addRow);
        col.addView(UiKit.spacer(this, 12));

        if (buddies.isEmpty()) {
            TextView empty = UiKit.label(
                    this,
                    "Noch keine Buddies hinterlegt. Füge eine Vertrauensperson hinzu, um den Anruf-Knopf zu nutzen.",
                    14.5f,
                    UiKit.color(this, R.color.ndb_text_secondary),
                    false
            );
            empty.setPadding(UiKit.dp(this, 14), UiKit.dp(this, 14), UiKit.dp(this, 14), UiKit.dp(this, 14));
            empty.setBackground(UiKit.roundedBox(this, UiKit.color(this, R.color.ndb_surface_variant), 0, 0, 14));
            col.addView(empty);
        } else {
            for (int i = 0; i < buddies.size(); i++) {
                if (i > 0) col.addView(UiKit.spacer(this, 10));
                col.addView(buildBuddyRow(buddies, i));
            }
        }

        col.addView(UiKit.divider(this));
        col.addView(UiKit.spacer(this, 4));

        // Help message sub-section
        col.addView(UiKit.label(this, "Vorlage für Hilfe-Nachricht", 16.5f, UiKit.color(this, R.color.ndb_text_primary), true));
        col.addView(UiKit.spacer(this, 4));
        col.addView(UiKit.label(
                this,
                "Wird beim Senden per SMS oder beim Teilen mit einer anderen App vorgeschlagen.",
                14f,
                UiKit.color(this, R.color.ndb_text_secondary),
                false
        ));
        col.addView(UiKit.spacer(this, 10));

        EditText smsInput = new EditText(this);
        smsInput.setText(settings.smsTemplate);
        smsInput.setMinLines(3);
        smsInput.setGravity(Gravity.TOP | Gravity.START);
        smsInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        smsInput.setTextColor(UiKit.color(this, R.color.ndb_text_primary));
        smsInput.setPadding(UiKit.dp(this, 14), UiKit.dp(this, 12), UiKit.dp(this, 14), UiKit.dp(this, 12));
        smsInput.setBackground(UiKit.roundedBox(
                this, UiKit.color(this, R.color.ndb_surface_variant), UiKit.color(this, R.color.ndb_outline), 1, 14
        ));
        col.addView(smsInput);
        col.addView(UiKit.spacer(this, 10));

        LinearLayout smsActions = new LinearLayout(this);
        smsActions.setOrientation(LinearLayout.HORIZONTAL);
        smsActions.setGravity(Gravity.END);

        TextView resetSmsBtn = UiKit.pillButton(
                this, "Standardtext",
                UiKit.color(this, R.color.ndb_surface_variant),
                UiKit.color(this, R.color.ndb_text_primary),
                UiKit.color(this, R.color.ndb_outline), 1, 12, 46,
                v -> {
                    prefs.resetSmsTemplate();
                    Toast.makeText(this, "Standardtext wiederhergestellt.", Toast.LENGTH_SHORT).show();
                    renderCurrentTab();
                }
        );
        smsActions.addView(resetSmsBtn);
        smsActions.addView(UiKit.hSpacer(this, 10));

        TextView saveSmsBtn = UiKit.pillButton(
                this, "Speichern",
                UiKit.color(this, R.color.ndb_primary),
                UiKit.color(this, R.color.ndb_on_primary),
                0, 0, 12, 46,
                v -> {
                    prefs.updateSmsTemplate(smsInput.getText().toString());
                    Toast.makeText(this, "Nachricht gespeichert.", Toast.LENGTH_SHORT).show();
                    renderCurrentTab();
                }
        );
        smsActions.addView(saveSmsBtn);
        col.addView(smsActions);

        return col;
    }

    // --- Kategorie 2 Inhalt: Mengen-Buttons je Alkoholart + Alkoholgehalt ---

    private View buildDrinksAndAmountsContent(Models.AppSettings settings) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        col.addView(UiKit.label(this, "Mengen-Buttons je Alkoholart", 16.5f, UiKit.color(this, R.color.ndb_text_primary), true));
        col.addView(UiKit.spacer(this, 4));
        col.addView(UiKit.label(
                this,
                "Tippe auf eine Menge zum Ändern, auf ✕ zum Entfernen oder füge weitere Mengen-Buttons hinzu (1 bis 8 je Getränk).",
                14f,
                UiKit.color(this, R.color.ndb_text_secondary),
                false
        ));
        col.addView(UiKit.spacer(this, 12));

        for (int cIdx = 0; cIdx < DrinkCategory.values().length; cIdx++) {
            DrinkCategory cat = DrinkCategory.values()[cIdx];
            if (cIdx > 0) col.addView(UiKit.spacer(this, 12));
            col.addView(buildCategoryAmountsEditor(cat, settings.quickAmountsFor(cat)));
        }

        col.addView(UiKit.divider(this));
        col.addView(UiKit.spacer(this, 4));

        // Standard ABV %
        col.addView(UiKit.label(this, "Standard-Alkoholgehalt (% Vol.)", 16.5f, UiKit.color(this, R.color.ndb_text_primary), true));
        col.addView(UiKit.spacer(this, 4));
        col.addView(UiKit.label(
                this,
                "Für die Schätzung des Reinalkohols in Gramm im Tagebuch.",
                14f,
                UiKit.color(this, R.color.ndb_text_secondary),
                false
        ));
        col.addView(UiKit.spacer(this, 10));

        LinearLayout abvRow = new LinearLayout(this);
        abvRow.setOrientation(LinearLayout.HORIZONTAL);
        EditText beerField = buildAbvInput("Bier %", settings.beerAbv, abvRow);
        abvRow.addView(UiKit.hSpacer(this, 10));
        EditText wineField = buildAbvInput("Wein %", settings.wineAbv, abvRow);
        abvRow.addView(UiKit.hSpacer(this, 10));
        EditText spiritsField = buildAbvInput("Spirituosen %", settings.spiritsAbv, abvRow);
        col.addView(abvRow);
        col.addView(UiKit.spacer(this, 12));

        LinearLayout abvBtnRow = new LinearLayout(this);
        abvBtnRow.setGravity(Gravity.END);
        TextView saveAbvBtn = UiKit.pillButton(
                this, "Alkoholwerte speichern",
                UiKit.color(this, R.color.ndb_primary),
                UiKit.color(this, R.color.ndb_on_primary),
                0, 0, 12, 46,
                v -> {
                    parseAndSaveAbv(DrinkCategory.BEER, beerField.getText().toString());
                    parseAndSaveAbv(DrinkCategory.WINE, wineField.getText().toString());
                    parseAndSaveAbv(DrinkCategory.SPIRITS, spiritsField.getText().toString());
                    Toast.makeText(this, "Alkoholwerte gespeichert.", Toast.LENGTH_SHORT).show();
                    renderCurrentTab();
                }
        );
        abvBtnRow.addView(saveAbvBtn);
        col.addView(abvBtnRow);

        return col;
    }

    private View buildCategoryAmountsEditor(DrinkCategory cat, List<Integer> currentAmounts) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(UiKit.dp(this, 14), UiKit.dp(this, 12), UiKit.dp(this, 14), UiKit.dp(this, 12));
        box.setBackground(UiKit.roundedBox(
                this, UiKit.color(this, R.color.ndb_bg), UiKit.color(this, R.color.ndb_outline), 1, 16
        ));

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView catTitle = UiKit.label(
                this,
                cat.getDisplayName() + " (" + currentAmounts.size() + " Buttons)",
                16f,
                UiKit.color(this, R.color.ndb_text_primary),
                true
        );
        catTitle.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(catTitle);

        TextView resetBtn = UiKit.pillButton(
                this, "Standard",
                UiKit.color(this, R.color.ndb_surface_variant),
                UiKit.color(this, R.color.ndb_text_secondary),
                UiKit.color(this, R.color.ndb_outline), 1, 10, 38,
                v -> {
                    prefs.resetQuickAmounts(cat);
                    Toast.makeText(this, cat.getDisplayName() + ": Standardmengen wiederhergestellt.", Toast.LENGTH_SHORT).show();
                    renderCurrentTab();
                }
        );
        resetBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13f);
        header.addView(resetBtn);
        box.addView(header);
        box.addView(UiKit.spacer(this, 10));

        // Display current amounts in clean 2-column rows (tap amount to edit, tap ✕ to remove)
        for (int i = 0; i < currentAmounts.size(); i += 2) {
            if (i > 0) box.addView(UiKit.spacer(this, 8));
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.addView(buildEditableAmountPill(cat, currentAmounts, i));
            if (i + 1 < currentAmounts.size()) {
                row.addView(UiKit.hSpacer(this, 8));
                row.addView(buildEditableAmountPill(cat, currentAmounts, i + 1));
            }
            box.addView(row);
        }

        if (currentAmounts.size() < QuickAmountHelper.MAX_BUTTONS_PER_CATEGORY) {
            box.addView(UiKit.spacer(this, 10));
            box.addView(UiKit.pillButton(
                    this,
                    "+ Menge für " + cat.getDisplayName() + " hinzufügen",
                    UiKit.color(this, R.color.ndb_primary_container),
                    UiKit.color(this, R.color.ndb_on_primary_container),
                    UiKit.color(this, R.color.ndb_primary), 1, 12, 44,
                    v -> showAmountDialog(cat, currentAmounts, -1)
            ));
        }

        return box;
    }

    private View buildEditableAmountPill(DrinkCategory cat, List<Integer> allAmounts, int index) {
        int ml = allAmounts.get(index);
        boolean canRemove = allAmounts.size() > 1;

        LinearLayout pill = new LinearLayout(this);
        pill.setOrientation(LinearLayout.HORIZONTAL);
        pill.setGravity(Gravity.CENTER_VERTICAL);
        pill.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        pill.setBackground(UiKit.roundedBox(
                this, UiKit.color(this, R.color.ndb_surface), UiKit.color(this, R.color.ndb_outline), 1, 12
        ));

        TextView editArea = UiKit.label(this, "+ " + ml + " ml", 15f, UiKit.color(this, R.color.ndb_text_primary), true);
        editArea.setGravity(Gravity.CENTER);
        editArea.setMinHeight(UiKit.dp(this, 44));
        editArea.setPadding(UiKit.dp(this, 8), UiKit.dp(this, 8), UiKit.dp(this, 4), UiKit.dp(this, 8));
        editArea.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        editArea.setClickable(true);
        editArea.setFocusable(true);
        editArea.setOnClickListener(v -> showAmountDialog(cat, allAmounts, index));
        pill.addView(editArea);

        if (canRemove) {
            TextView removeBtn = UiKit.label(this, "✕", 15f, UiKit.color(this, R.color.ndb_accent), true);
            removeBtn.setGravity(Gravity.CENTER);
            removeBtn.setMinWidth(UiKit.dp(this, 38));
            removeBtn.setMinHeight(UiKit.dp(this, 44));
            removeBtn.setPadding(UiKit.dp(this, 6), UiKit.dp(this, 8), UiKit.dp(this, 10), UiKit.dp(this, 8));
            removeBtn.setClickable(true);
            removeBtn.setFocusable(true);
            removeBtn.setOnClickListener(v -> {
                List<Integer> updated = new ArrayList<>(allAmounts);
                updated.remove(index);
                prefs.updateQuickAmounts(cat, updated);
                Toast.makeText(this, "+" + ml + " ml entfernt.", Toast.LENGTH_SHORT).show();
                renderCurrentTab();
            });
            pill.addView(removeBtn);
        }

        return pill;
    }

    private void showAmountDialog(DrinkCategory cat, List<Integer> currentAmounts, int editIndex) {
        boolean isAdd = (editIndex < 0);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = UiKit.dp(this, 20);
        box.setPadding(pad, UiKit.dp(this, 14), pad, UiKit.dp(this, 4));

        EditText mlInput = new EditText(this);
        mlInput.setHint("Menge in ml (z. B. 20, 100, 330)");
        mlInput.setInputType(InputType.TYPE_CLASS_NUMBER);
        mlInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        mlInput.setSingleLine(true);
        if (!isAdd) {
            mlInput.setText(String.valueOf(currentAmounts.get(editIndex)));
            mlInput.setSelection(mlInput.getText().length());
        }
        box.addView(mlInput);

        new AlertDialog.Builder(this)
                .setTitle(isAdd ? "Neue Menge für " + cat.getDisplayName() : "Menge für " + cat.getDisplayName() + " ändern")
                .setView(box)
                .setPositiveButton("Speichern", (d, which) -> {
                    String raw = mlInput.getText().toString().trim();
                    int val;
                    try {
                        val = Integer.parseInt(raw);
                    } catch (NumberFormatException e) {
                        Toast.makeText(this, "Bitte eine gültige Zahl eingeben.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (val < QuickAmountHelper.MIN_AMOUNT_ML || val > QuickAmountHelper.MAX_AMOUNT_ML) {
                        Toast.makeText(this, "Bitte eine Menge zwischen 1 und 5000 ml wählen.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    List<Integer> updated = new ArrayList<>(currentAmounts);
                    if (isAdd) {
                        if (updated.contains(val)) {
                            Toast.makeText(this, "+" + val + " ml gibt es bereits.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        updated.add(val);
                    } else {
                        if (updated.contains(val) && updated.get(editIndex) != val) {
                            Toast.makeText(this, "+" + val + " ml gibt es bereits.", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        updated.set(editIndex, val);
                    }
                    Collections.sort(updated);
                    prefs.updateQuickAmounts(cat, updated);
                    Toast.makeText(this, cat.getDisplayName() + "-Buttons aktualisiert.", Toast.LENGTH_SHORT).show();
                    renderCurrentTab();
                })
                .setNegativeButton("Abbrechen", null)
                .show();
    }

    // --- Kategorie 3 Inhalt: Tages-Erinnerung ---

    private View buildDailyReminderContent(Models.AppSettings settings) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        LinearLayout header = new LinearLayout(this);
        header.setOrientation(LinearLayout.HORIZONTAL);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView desc = UiKit.label(
                this,
                "Erinnert dich einmal täglich freundlich an dein Tagebuch.",
                14.5f,
                UiKit.color(this, R.color.ndb_text_secondary),
                false
        );
        desc.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(desc);
        header.addView(UiKit.hSpacer(this, 10));

        Switch toggle = new Switch(this);
        toggle.setChecked(settings.reminderEnabled);
        toggle.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                if (ReminderScheduler.hasNotificationPermission(this)) {
                    prefs.updateReminder(true, settings.reminderHour, settings.reminderMinute);
                    ReminderScheduler.scheduleDailyReminder(this, settings.reminderHour, settings.reminderMinute);
                    Toast.makeText(
                            this,
                            String.format(GERMAN, "Tages-Erinnerung um %02d:%02d Uhr aktiviert.", settings.reminderHour, settings.reminderMinute),
                            Toast.LENGTH_SHORT
                    ).show();
                    renderCurrentTab();
                } else {
                    pendingEnableReminder = true;
                    requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIFICATION_PERMISSION);
                }
            } else {
                prefs.updateReminder(false, settings.reminderHour, settings.reminderMinute);
                ReminderScheduler.cancelDailyReminder(this);
                Toast.makeText(this, "Tages-Erinnerung deaktiviert.", Toast.LENGTH_SHORT).show();
                renderCurrentTab();
            }
        });
        header.addView(toggle);
        col.addView(header);

        if (settings.reminderEnabled) {
            col.addView(UiKit.spacer(this, 12));

            LinearLayout timeRow = new LinearLayout(this);
            timeRow.setOrientation(LinearLayout.HORIZONTAL);
            timeRow.setGravity(Gravity.CENTER_VERTICAL);

            String timeLabel = String.format(GERMAN, "Uhrzeit: %02d:%02d Uhr", settings.reminderHour, settings.reminderMinute);
            TextView timeTv = UiKit.label(this, timeLabel, 16.5f, UiKit.color(this, R.color.ndb_text_primary), true);
            timeTv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            timeRow.addView(timeTv);
            timeRow.addView(UiKit.hSpacer(this, 8));

            TextView changeTimeBtn = UiKit.pillButton(
                    this, "Zeit ändern",
                    UiKit.color(this, R.color.ndb_primary_container),
                    UiKit.color(this, R.color.ndb_on_primary_container),
                    UiKit.color(this, R.color.ndb_primary), 1, 12, 46,
                    v -> openReminderTimePicker(settings)
            );
            timeRow.addView(changeTimeBtn);
            col.addView(timeRow);

            col.addView(UiKit.spacer(this, 10));
            col.addView(UiKit.pillButton(
                    this, "Test-Benachrichtigung senden",
                    UiKit.color(this, R.color.ndb_surface_variant),
                    UiKit.color(this, R.color.ndb_text_primary),
                    UiKit.color(this, R.color.ndb_outline), 1, 12, 46,
                    v -> {
                        if (ReminderScheduler.hasNotificationPermission(this)) {
                            ReminderScheduler.showReminderNotification(this);
                            Toast.makeText(this, "Test-Benachrichtigung gesendet.", Toast.LENGTH_SHORT).show();
                        } else {
                            pendingEnableReminder = true;
                            requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, REQ_NOTIFICATION_PERMISSION);
                        }
                    }
            ));
        }

        return col;
    }

    private void openReminderTimePicker(Models.AppSettings settings) {
        new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    prefs.updateReminder(true, hourOfDay, minute);
                    ReminderScheduler.scheduleDailyReminder(this, hourOfDay, minute);
                    Toast.makeText(
                            this,
                            String.format(GERMAN, "Erinnerung auf %02d:%02d Uhr gestellt.", hourOfDay, minute),
                            Toast.LENGTH_SHORT
                    ).show();
                    renderCurrentTab();
                },
                settings.reminderHour,
                settings.reminderMinute,
                true
        ).show();
    }

    // --- Kategorie 4 Inhalt: Datensicherung (CSV Export & Import) ---

    private View buildCsvBackupContent() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        col.addView(UiKit.label(
                this,
                "Sichere dein gesamtes Tagebuch als CSV-Datei (für Excel / Sicherung) oder importiere eine zuvor exportierte CSV-Datei. Bereits vorhandene Einträge werden beim Import nicht doppelt angelegt.",
                14.5f,
                UiKit.color(this, R.color.ndb_text_secondary),
                false
        ));
        col.addView(UiKit.spacer(this, 14));

        col.addView(UiKit.pillButton(
                this, "Tagebuch als CSV speichern (Export)",
                UiKit.color(this, R.color.ndb_primary),
                UiKit.color(this, R.color.ndb_on_primary),
                0, 0, 14, 54,
                v -> launchSaveCsvPicker()
        ));
        col.addView(UiKit.spacer(this, 10));

        col.addView(UiKit.pillButton(
                this, "Tagebuch aus CSV importieren",
                UiKit.color(this, R.color.ndb_surface_variant),
                UiKit.color(this, R.color.ndb_primary),
                UiKit.color(this, R.color.ndb_primary), 2, 14, 54,
                v -> launchImportCsvPicker()
        ));

        return col;
    }

    // --- Kategorie 5 Inhalt: Darstellung & Berechtigungen ---

    private View buildSystemAndPermissionsContent() {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);

        float fontScale = getResources().getConfiguration().fontScale;
        int scalePercent = Math.round(fontScale * 100f);

        col.addView(UiKit.label(this, "Schriftgröße & Lesbarkeit", 16.5f, UiKit.color(this, R.color.ndb_text_primary), true));
        col.addView(UiKit.spacer(this, 4));
        col.addView(UiKit.label(
                this,
                "Die App nutzt automatisch deine Android-System-Schriftgröße (aktuell: " + scalePercent + " %).",
                14.5f,
                UiKit.color(this, R.color.ndb_text_secondary),
                false
        ));
        col.addView(UiKit.spacer(this, 10));
        col.addView(UiKit.pillButton(
                this, "Android-Schriftgröße anpassen",
                UiKit.color(this, R.color.ndb_surface_variant),
                UiKit.color(this, R.color.ndb_primary),
                UiKit.color(this, R.color.ndb_primary), 1, 14, 48,
                v -> {
                    try {
                        startActivity(new Intent(Settings.ACTION_DISPLAY_SETTINGS));
                    } catch (Exception e) {
                        Toast.makeText(this, "Display-Einstellungen konnten nicht geöffnet werden.", Toast.LENGTH_SHORT).show();
                    }
                }
        ));

        col.addView(UiKit.divider(this));
        col.addView(UiKit.spacer(this, 4));

        boolean callOk = BuddyTelephonyHelper.hasCallPermission(this);
        boolean smsOk = BuddyTelephonyHelper.hasSmsPermission(this);
        col.addView(UiKit.label(this, "Berechtigungen & SMS-Hinweis", 16.5f, UiKit.color(this, R.color.ndb_text_primary), true));
        col.addView(UiKit.spacer(this, 10));
        col.addView(buildPermissionRow("Direkte Telefonanrufe", callOk ? "✓ Aktiv" : "Fehlt", callOk));
        col.addView(UiKit.divider(this));
        col.addView(buildPermissionRow(
                "SMS-Versand",
                smsOk ? "✓ Direktversand aktiv" : "✓ Über SMS-App",
                true
        ));

        if (!callOk) {
            col.addView(UiKit.spacer(this, 12));
            col.addView(UiKit.pillButton(
                    this, "Telefon-Berechtigung erteilen",
                    UiKit.color(this, R.color.ndb_primary),
                    UiKit.color(this, R.color.ndb_on_primary),
                    0, 0, 14, 50,
                    v -> requestPermissions(new String[]{Manifest.permission.CALL_PHONE}, REQ_CALL_PERMISSION)
            ));
        }

        if (!smsOk) {
            col.addView(UiKit.spacer(this, 12));
            col.addView(UiKit.label(
                    this,
                    "Hinweis zu SMS: Android schützt private Apps vor stillem SMS-Versand. Deshalb öffnet No-Drink Buddy einfach deine gewohnte SMS-App mit allen Empfängern & Text vorbefüllt – oder teilt den Text mit einer anderen beliebigen App.\n\nOptional für Direktversand ohne SMS-App: App-Info öffnen → oben rechts ⋮ → „Eingeschränkte Einstellungen zulassen“ → Berechtigungen → SMS erlauben.",
                    14f,
                    UiKit.color(this, R.color.ndb_text_secondary),
                    false
            ));
            col.addView(UiKit.spacer(this, 10));
            col.addView(UiKit.pillButton(
                    this, "App-Info in Android öffnen",
                    UiKit.color(this, R.color.ndb_surface_variant),
                    UiKit.color(this, R.color.ndb_primary),
                    UiKit.color(this, R.color.ndb_primary), 1, 14, 48,
                    v -> BuddyTelephonyHelper.openAppInfoSettings(this)
            ));
        }

        return col;
    }

    private View buildBuddyRow(List<Models.Buddy> buddies, int index) {
        Models.Buddy buddy = buddies.get(index);
        boolean isPrimary = (index == 0);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(UiKit.dp(this, 14), UiKit.dp(this, 12), UiKit.dp(this, 14), UiKit.dp(this, 12));
        box.setBackground(UiKit.roundedBox(
                this,
                UiKit.color(this, R.color.ndb_bg),
                isPrimary ? UiKit.color(this, R.color.ndb_buddy) : UiKit.color(this, R.color.ndb_outline),
                isPrimary ? 2 : 1, 16
        ));

        LinearLayout titleLine = new LinearLayout(this);
        titleLine.setOrientation(LinearLayout.HORIZONTAL);
        titleLine.setGravity(Gravity.CENTER_VERTICAL);

        TextView rankBadge = UiKit.label(
                this,
                isPrimary ? "#1 Haupt-Buddy" : "#" + (index + 1),
                13f,
                isPrimary ? UiKit.color(this, R.color.ndb_on_buddy_container) : UiKit.color(this, R.color.ndb_text_secondary),
                true
        );
        rankBadge.setPadding(UiKit.dp(this, 8), UiKit.dp(this, 3), UiKit.dp(this, 8), UiKit.dp(this, 3));
        rankBadge.setBackground(UiKit.roundedBox(
                this,
                isPrimary ? UiKit.color(this, R.color.ndb_buddy_container) : UiKit.color(this, R.color.ndb_surface_variant),
                0, 0, 8
        ));
        titleLine.addView(rankBadge);
        titleLine.addView(UiKit.hSpacer(this, 8));
        TextView nameTv = UiKit.label(this, buddy.name, 17f, UiKit.color(this, R.color.ndb_text_primary), true);
        nameTv.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        titleLine.addView(nameTv);
        box.addView(titleLine);

        TextView phoneTv = UiKit.label(this, buddy.phoneNumber, 15f, UiKit.color(this, R.color.ndb_text_secondary), false);
        phoneTv.setPadding(0, UiKit.dp(this, 4), 0, UiKit.dp(this, 10));
        box.addView(phoneTv);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        actions.setGravity(Gravity.CENTER_VERTICAL);

        TextView upBtn = smallActionBtn("↑", index > 0, v -> {
            List<Models.Buddy> moved = BuddyOrderHelper.move(buddies, index, index - 1);
            db.updateBuddyOrder(moved);
            renderCurrentTab();
        });
        upBtn.setLayoutParams(new LinearLayout.LayoutParams(UiKit.dp(this, 48), LinearLayout.LayoutParams.WRAP_CONTENT));
        actions.addView(upBtn);
        actions.addView(UiKit.hSpacer(this, 8));

        TextView downBtn = smallActionBtn("↓", index < buddies.size() - 1, v -> {
            List<Models.Buddy> moved = BuddyOrderHelper.move(buddies, index, index + 1);
            db.updateBuddyOrder(moved);
            renderCurrentTab();
        });
        downBtn.setLayoutParams(new LinearLayout.LayoutParams(UiKit.dp(this, 48), LinearLayout.LayoutParams.WRAP_CONTENT));
        actions.addView(downBtn);
        actions.addView(UiKit.hSpacer(this, 8));

        TextView editBtn = UiKit.pillButton(
                this, "Ändern",
                UiKit.color(this, R.color.ndb_surface),
                UiKit.color(this, R.color.ndb_text_primary),
                UiKit.color(this, R.color.ndb_outline), 1, 10, 44,
                v -> showBuddyEditorDialog(buddy)
        );
        editBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        editBtn.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        actions.addView(editBtn);
        actions.addView(UiKit.hSpacer(this, 8));

        TextView delBtn = UiKit.pillButton(
                this, "Löschen",
                UiKit.color(this, R.color.ndb_surface),
                UiKit.color(this, R.color.ndb_accent),
                UiKit.color(this, R.color.ndb_outline), 1, 10, 44,
                v -> confirmDeleteBuddy(buddy)
        );
        delBtn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        delBtn.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        actions.addView(delBtn);

        box.addView(actions);
        return box;
    }

    private void confirmDeleteBuddy(Models.Buddy buddy) {
        new AlertDialog.Builder(this)
                .setTitle("Buddy entfernen?")
                .setMessage(buddy.name + " (" + buddy.phoneNumber + ") wirklich aus deiner Buddy-Liste entfernen?")
                .setPositiveButton("Entfernen", (d, which) -> {
                    db.deleteBuddy(buddy.id);
                    Toast.makeText(this, buddy.name + " entfernt.", Toast.LENGTH_SHORT).show();
                    renderCurrentTab();
                })
                .setNegativeButton("Abbrechen", null)
                .show();
    }

    private TextView smallActionBtn(String symbol, boolean enabled, View.OnClickListener onClick) {
        TextView btn = UiKit.pillButton(
                this, symbol,
                UiKit.color(this, R.color.ndb_surface),
                enabled ? UiKit.color(this, R.color.ndb_text_primary) : UiKit.color(this, R.color.ndb_outline),
                UiKit.color(this, R.color.ndb_outline), 1, 10, 44,
                onClick
        );
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18f);
        btn.setEnabled(enabled);
        btn.setPadding(UiKit.dp(this, 6), UiKit.dp(this, 4), UiKit.dp(this, 6), UiKit.dp(this, 4));
        return btn;
    }

    private EditText buildAbvInput(String label, double value, LinearLayout parent) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        col.addView(UiKit.label(this, label, 14f, UiKit.color(this, R.color.ndb_text_secondary), true));
        col.addView(UiKit.spacer(this, 4));

        EditText et = new EditText(this);
        et.setText(String.format(Locale.US, "%.1f", value));
        et.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        et.setSingleLine(true);
        et.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        et.setTextColor(UiKit.color(this, R.color.ndb_text_primary));
        et.setPadding(UiKit.dp(this, 12), UiKit.dp(this, 10), UiKit.dp(this, 12), UiKit.dp(this, 10));
        et.setBackground(UiKit.roundedBox(
                this, UiKit.color(this, R.color.ndb_surface_variant), UiKit.color(this, R.color.ndb_outline), 1, 12
        ));
        col.addView(et);
        parent.addView(col);
        return et;
    }

    private void parseAndSaveAbv(DrinkCategory cat, String raw) {
        try {
            double parsed = Double.parseDouble(raw.trim().replace(',', '.'));
            prefs.updateAbv(cat, parsed);
        } catch (Exception ignored) {}
    }

    private View buildPermissionRow(String title, String statusText, boolean positive) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        TextView left = UiKit.label(this, title, 15.5f, UiKit.color(this, R.color.ndb_text_primary), false);
        left.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        row.addView(left);
        row.addView(UiKit.label(
                this,
                statusText,
                14.5f,
                positive ? UiKit.color(this, R.color.ndb_primary) : UiKit.color(this, R.color.ndb_accent),
                true
        ));
        return row;
    }

    // =========================================================================
    // DIALOGS & WORKFLOWS (CALL, SMS / SHARE TEXT, BUDDY EDITOR, CSV EXPORT/IMPORT)
    // =========================================================================

    private void showBuddyEditorDialog(Models.Buddy existing) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = UiKit.dp(this, 20);
        box.setPadding(pad, UiKit.dp(this, 14), pad, UiKit.dp(this, 4));

        EditText nameInput = new EditText(this);
        nameInput.setHint("Name (z. B. Anna)");
        nameInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        nameInput.setSingleLine(true);
        if (existing != null) nameInput.setText(existing.name);
        box.addView(nameInput);

        box.addView(UiKit.spacer(this, 12));

        EditText phoneInput = new EditText(this);
        phoneInput.setHint("Telefonnummer (z. B. +49 170 ...)");
        phoneInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f);
        phoneInput.setInputType(InputType.TYPE_CLASS_PHONE);
        phoneInput.setSingleLine(true);
        if (existing != null) phoneInput.setText(existing.phoneNumber);
        box.addView(phoneInput);

        new AlertDialog.Builder(this)
                .setTitle(existing == null ? "Buddy hinzufügen" : "Buddy bearbeiten")
                .setView(box)
                .setPositiveButton("Speichern", (d, which) -> {
                    String name = nameInput.getText().toString().trim();
                    String phone = phoneInput.getText().toString().trim();
                    if (name.isEmpty() || phone.isEmpty()) {
                        Toast.makeText(this, "Bitte Name und Nummer eingeben.", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (existing == null) {
                        db.insertBuddy(name, phone);
                        Toast.makeText(this, name + " hinzugefügt.", Toast.LENGTH_SHORT).show();
                    } else {
                        db.updateBuddy(existing.id, name, phone);
                        Toast.makeText(this, name + " aktualisiert.", Toast.LENGTH_SHORT).show();
                    }
                    renderCurrentTab();
                })
                .setNegativeButton("Abbrechen", null)
                .show();
    }

    private void showSmsConfirmDialog(List<Models.Buddy> buddies, String template) {
        StringBuilder names = new StringBuilder();
        for (int i = 0; i < buddies.size(); i++) {
            if (i > 0) names.append(", ");
            names.append(buddies.get(i).name);
        }

        boolean directSms = BuddyTelephonyHelper.hasSmsPermission(this);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = UiKit.dp(this, 20);
        box.setPadding(pad, UiKit.dp(this, 12), pad, UiKit.dp(this, 8));

        box.addView(UiKit.label(
                this,
                "Buddies (" + buddies.size() + "): " + names,
                15f,
                UiKit.color(this, R.color.ndb_text_primary),
                true
        ));
        box.addView(UiKit.spacer(this, 8));

        EditText msgInput = new EditText(this);
        msgInput.setText(template);
        msgInput.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f);
        msgInput.setMinLines(3);
        msgInput.setGravity(Gravity.TOP | Gravity.START);
        box.addView(msgInput);
        box.addView(UiKit.spacer(this, 14));

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Nachricht senden")
                .setView(box)
                .setNegativeButton("Abbrechen", null)
                .create();

        // Large, crystal-clear stacked buttons inside the dialog (deep-blue Buddy palette)
        TextView smsActionBtn = UiKit.pillButton(
                this,
                directSms ? "Direkt per SMS senden" : "In SMS-App öffnen",
                UiKit.color(this, R.color.ndb_buddy),
                UiKit.color(this, R.color.ndb_on_buddy),
                0, 0, 14, 52,
                v -> {
                    String msg = msgInput.getText().toString().trim();
                    if (!msg.isEmpty()) {
                        dialog.dismiss();
                        executeSmsBroadcast(msg);
                    }
                }
        );
        box.addView(smsActionBtn);

        if (!directSms) {
            box.addView(UiKit.spacer(this, 4));
            box.addView(UiKit.label(
                    this,
                    "Öffnet die SMS-App mit Empfängern & Text vorbefüllt.",
                    13f,
                    UiKit.color(this, R.color.ndb_text_secondary),
                    false
            ));
        }

        box.addView(UiKit.spacer(this, 12));

        TextView shareOtherAppBtn = UiKit.pillButton(
                this,
                "Text mit anderer App teilen",
                UiKit.color(this, R.color.ndb_buddy_container),
                UiKit.color(this, R.color.ndb_on_buddy_container),
                UiKit.color(this, R.color.ndb_buddy), 1, 14, 52,
                v -> {
                    String msg = msgInput.getText().toString().trim();
                    if (!msg.isEmpty()) {
                        dialog.dismiss();
                        if (BuddyTelephonyHelper.shareMessageToMessenger(this, msg)) {
                            showCallFollowUp = false;
                            lastCalledBuddyIndex = -1;
                            lastCalledBuddyName = null;
                            db.insertBuddyContactLog(
                                    LocalDate.now().toString(),
                                    System.currentTimeMillis(),
                                    "SHARE_APP",
                                    "Mit anderer App geteilt"
                            );
                            renderCurrentTab();
                        }
                    }
                }
        );
        box.addView(shareOtherAppBtn);
        box.addView(UiKit.spacer(this, 4));
        box.addView(UiKit.label(
                this,
                "Wähle eine beliebige installierte App (z. B. Messenger, E-Mail).",
                13f,
                UiKit.color(this, R.color.ndb_text_secondary),
                false
        ));

        dialog.show();
    }

    private void initiateBuddyCall(int buddyIndex, Models.Buddy buddy) {
        if (BuddyTelephonyHelper.hasCallPermission(this)) {
            executeBuddyCall(buddyIndex, buddy);
        } else {
            pendingCallIndex = buddyIndex;
            pendingCallBuddy = buddy;
            requestPermissions(new String[]{Manifest.permission.CALL_PHONE}, REQ_CALL_PERMISSION);
        }
    }

    private void executeBuddyCall(int buddyIndex, Models.Buddy buddy) {
        lastCalledBuddyIndex = buddyIndex;
        lastCalledBuddyName = buddy.name;
        awaitingCallReturn = true;
        showCallFollowUp = false;

        db.insertBuddyContactLog(
                LocalDate.now().toString(),
                System.currentTimeMillis(),
                "CALL",
                buddy.name
        );

        boolean direct = BuddyTelephonyHelper.placeCall(this, buddy.phoneNumber);
        if (!direct) {
            Toast.makeText(
                    this,
                    "Wählfeld für " + buddy.name + " geöffnet (für Sofort-Anruf Berechtigung erteilen).",
                    Toast.LENGTH_LONG
            ).show();
        }
    }

    private void executeSmsBroadcast(String message) {
        List<Models.Buddy> buddies = db.getAllBuddiesOrdered();
        BuddyTelephonyHelper.SmsResult res = BuddyTelephonyHelper.sendSmsToAllBuddies(this, buddies, message);
        Toast.makeText(this, res.message, Toast.LENGTH_LONG).show();
        if (res.success) {
            showCallFollowUp = false;
            lastCalledBuddyIndex = -1;
            lastCalledBuddyName = null;
            db.insertBuddyContactLog(
                    LocalDate.now().toString(),
                    System.currentTimeMillis(),
                    res.openedApp ? "SMS_COMPOSER" : "SMS_BROADCAST",
                    res.sentCount + " Buddies"
            );
            renderCurrentTab();
        }
    }

    private String buildCurrentDiaryCsv() {
        List<Models.DrinkEntry> allEntries = db.getAllDrinkEntries();
        Models.AppSettings settings = prefs.loadSettings();
        return CsvExporter.buildDiaryCsv(
                allEntries,
                settings.firstTrackingDate,
                LocalDate.now(),
                ZoneId.systemDefault()
        );
    }

    private void launchSaveCsvPicker() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("text/csv");
        intent.putExtra(Intent.EXTRA_TITLE, "no-drink-buddy-tagebuch-" + LocalDate.now() + ".csv");
        startActivityForResult(intent, REQ_SAVE_CSV);
    }

    private void launchImportCsvPicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{
                "text/csv",
                "text/comma-separated-values",
                "text/plain",
                "application/csv"
        });
        startActivityForResult(intent, REQ_IMPORT_CSV);
    }

    private void importCsvFromUri(Uri uri) {
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            if (in == null) {
                Toast.makeText(this, "CSV-Datei konnte nicht geöffnet werden.", Toast.LENGTH_LONG).show();
                return;
            }
            ByteArrayOutputStream buffer = new ByteArrayOutputStream();
            byte[] chunk = new byte[4096];
            int n;
            while ((n = in.read(chunk)) != -1) {
                buffer.write(chunk, 0, n);
            }
            String csvText = buffer.toString(StandardCharsets.UTF_8.name());
            CsvImporter.ParsedCsv parsed = CsvImporter.parseDiaryCsv(csvText, ZoneId.systemDefault());

            if (parsed.earliestTrackedDate == null && parsed.entries.isEmpty()) {
                new AlertDialog.Builder(this)
                        .setTitle("Import fehlgeschlagen")
                        .setMessage("Die ausgewählte Datei enthält keine gültigen Tagebuch-Daten im No-Drink Buddy CSV-Format.")
                        .setPositiveButton("OK", null)
                        .show();
                return;
            }

            if (parsed.earliestTrackedDate != null) {
                prefs.ensureFirstTrackingDateNotAfter(parsed.earliestTrackedDate);
            }

            int[] counts = db.importDrinkEntriesAvoidingDuplicates(parsed.entries);
            int added = counts[0];
            int duplicates = counts[1];

            StringBuilder summary = new StringBuilder();
            summary.append(added).append(added == 1 ? " Eintrag importiert." : " Einträge importiert.");
            if (duplicates > 0) {
                summary.append("\n").append(duplicates).append(" bereits vorhandene Einträge wurden übersprungen.");
            }
            if (parsed.earliestTrackedDate != null) {
                summary.append("\nAlkoholfreie Tage ab ")
                        .append(parsed.earliestTrackedDate.format(SHORT_DATE_FMT))
                        .append(" übernommen.");
            }
            if (parsed.skippedInvalidRows > 0) {
                summary.append("\n").append(parsed.skippedInvalidRows).append(" ungültige Zeilen übersprungen.");
            }

            renderCurrentTab();
            new AlertDialog.Builder(this)
                    .setTitle("CSV-Import abgeschlossen")
                    .setMessage(summary.toString())
                    .setPositiveButton("OK", null)
                    .show();
        } catch (Exception e) {
            Toast.makeText(this, "Import fehlgeschlagen: " + e.getLocalizedMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQ_CALL_PERMISSION && pendingCallBuddy != null) {
            Models.Buddy b = pendingCallBuddy;
            int idx = pendingCallIndex;
            pendingCallBuddy = null;
            pendingCallIndex = -1;
            executeBuddyCall(idx, b);
        } else if (requestCode == REQ_NOTIFICATION_PERMISSION) {
            boolean granted = ReminderScheduler.hasNotificationPermission(this);
            if (pendingEnableReminder) {
                pendingEnableReminder = false;
                Models.AppSettings s = prefs.loadSettings();
                if (granted) {
                    prefs.updateReminder(true, s.reminderHour, s.reminderMinute);
                    ReminderScheduler.scheduleDailyReminder(this, s.reminderHour, s.reminderMinute);
                    Toast.makeText(
                            this,
                            String.format(GERMAN, "Tages-Erinnerung um %02d:%02d Uhr aktiviert.", s.reminderHour, s.reminderMinute),
                            Toast.LENGTH_SHORT
                    ).show();
                } else {
                    prefs.updateReminder(false, s.reminderHour, s.reminderMinute);
                    Toast.makeText(this, "Ohne Benachrichtigungs-Berechtigung kann keine Erinnerung angezeigt werden.", Toast.LENGTH_LONG).show();
                }
            }
            renderCurrentTab();
        } else {
            renderCurrentTab();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            return;
        }
        Uri uri = data.getData();
        if (requestCode == REQ_PICK_CONTACT) {
            BuddyTelephonyHelper.PickedContact contact =
                    BuddyTelephonyHelper.extractPickedPhoneContact(this, uri);
            if (contact != null) {
                db.insertBuddy(contact.name, contact.phoneNumber);
                Toast.makeText(this, contact.name + " als Buddy hinzugefügt.", Toast.LENGTH_SHORT).show();
                renderCurrentTab();
            } else {
                Toast.makeText(this, "Kontakt konnte nicht gelesen werden.", Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == REQ_SAVE_CSV) {
            try (OutputStream out = getContentResolver().openOutputStream(uri)) {
                if (out != null) {
                    out.write(buildCurrentDiaryCsv().getBytes(StandardCharsets.UTF_8));
                    Toast.makeText(this, "Tagebuch als CSV gespeichert.", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "Speichern fehlgeschlagen: " + e.getLocalizedMessage(), Toast.LENGTH_LONG).show();
            }
        } else if (requestCode == REQ_IMPORT_CSV) {
            importCsvFromUri(uri);
        }
    }
}
