package de.nodrinkbuddy.app.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class AppDatabaseHelper extends SQLiteOpenHelper {
    private static final String DB_NAME = "no_drink_buddy.db";
    private static final int DB_VERSION = 1;

    private static volatile AppDatabaseHelper instance;

    public static AppDatabaseHelper getInstance(Context context) {
        if (instance == null) {
            synchronized (AppDatabaseHelper.class) {
                if (instance == null) {
                    instance = new AppDatabaseHelper(context.getApplicationContext());
                }
            }
        }
        return instance;
    }

    private AppDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE drink_entries (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "date_iso TEXT NOT NULL," +
                        "timestamp_ms INTEGER NOT NULL," +
                        "category TEXT NOT NULL," +
                        "volume_ml INTEGER NOT NULL," +
                        "abv_percent REAL NOT NULL" +
                        ")"
        );
        db.execSQL("CREATE INDEX idx_drink_entries_date ON drink_entries(date_iso)");

        db.execSQL(
                "CREATE TABLE buddies (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "name TEXT NOT NULL," +
                        "phone_number TEXT NOT NULL," +
                        "sort_order INTEGER NOT NULL" +
                        ")"
        );

        db.execSQL(
                "CREATE TABLE buddy_contact_logs (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                        "date_iso TEXT NOT NULL," +
                        "timestamp_ms INTEGER NOT NULL," +
                        "action_type TEXT NOT NULL," +
                        "detail TEXT NOT NULL" +
                        ")"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Initial version 1
    }

    // --- Drink entries ---

    public long insertDrinkEntry(
            String dateIso,
            long timestampMillis,
            DrinkCategory category,
            int volumeMl,
            double abvPercent
    ) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("date_iso", dateIso);
        cv.put("timestamp_ms", timestampMillis);
        cv.put("category", category.name());
        cv.put("volume_ml", volumeMl);
        cv.put("abv_percent", abvPercent);
        return db.insert("drink_entries", null, cv);
    }

    public void deleteDrinkEntry(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("drink_entries", "id = ?", new String[]{String.valueOf(id)});
    }

    public Models.DrinkEntry getLatestDrinkForDate(String dateIso) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(
                "drink_entries",
                null,
                "date_iso = ?",
                new String[]{dateIso},
                null,
                null,
                "timestamp_ms DESC, id DESC",
                "1"
        )) {
            if (c.moveToFirst()) {
                return readDrinkEntry(c);
            }
            return null;
        }
    }

    public List<Models.DrinkEntry> getAllDrinkEntries() {
        List<Models.DrinkEntry> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(
                "drink_entries",
                null,
                null,
                null,
                null,
                null,
                "date_iso DESC, timestamp_ms DESC, id DESC"
        )) {
            while (c.moveToNext()) {
                list.add(readDrinkEntry(c));
            }
        }
        return list;
    }

    public int[] importDrinkEntriesAvoidingDuplicates(List<Models.DrinkEntry> imported) {
        int added = 0;
        int skipped = 0;
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            for (Models.DrinkEntry e : imported) {
                boolean exists = false;
                try (Cursor c = db.rawQuery(
                        "SELECT 1 FROM drink_entries WHERE date_iso = ? AND timestamp_ms = ? AND category = ? AND volume_ml = ? LIMIT 1",
                        new String[]{
                                e.dateIso,
                                String.valueOf(e.timestampMillis),
                                e.category.name(),
                                String.valueOf(e.volumeMl)
                        }
                )) {
                    exists = c.moveToFirst();
                }
                if (exists) {
                    skipped++;
                } else {
                    ContentValues cv = new ContentValues();
                    cv.put("date_iso", e.dateIso);
                    cv.put("timestamp_ms", e.timestampMillis);
                    cv.put("category", e.category.name());
                    cv.put("volume_ml", e.volumeMl);
                    cv.put("abv_percent", e.abvPercent);
                    db.insert("drink_entries", null, cv);
                    added++;
                }
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return new int[]{added, skipped};
    }

    private Models.DrinkEntry readDrinkEntry(Cursor c) {
        return new Models.DrinkEntry(
                c.getLong(c.getColumnIndexOrThrow("id")),
                c.getString(c.getColumnIndexOrThrow("date_iso")),
                c.getLong(c.getColumnIndexOrThrow("timestamp_ms")),
                DrinkCategory.fromNameOrDefault(c.getString(c.getColumnIndexOrThrow("category"))),
                c.getInt(c.getColumnIndexOrThrow("volume_ml")),
                c.getDouble(c.getColumnIndexOrThrow("abv_percent"))
        );
    }

    // --- Buddies ---

    public List<Models.Buddy> getAllBuddiesOrdered() {
        List<Models.Buddy> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.query(
                "buddies",
                null,
                null,
                null,
                null,
                null,
                "sort_order ASC, id ASC"
        )) {
            while (c.moveToNext()) {
                list.add(new Models.Buddy(
                        c.getLong(c.getColumnIndexOrThrow("id")),
                        c.getString(c.getColumnIndexOrThrow("name")),
                        c.getString(c.getColumnIndexOrThrow("phone_number")),
                        c.getInt(c.getColumnIndexOrThrow("sort_order"))
                ));
            }
        }
        return list;
    }

    public long insertBuddy(String name, String phoneNumber) {
        SQLiteDatabase db = getWritableDatabase();
        int nextOrder = 0;
        try (Cursor c = db.rawQuery("SELECT COALESCE(MAX(sort_order), -1) FROM buddies", null)) {
            if (c.moveToFirst()) {
                nextOrder = c.getInt(0) + 1;
            }
        }
        ContentValues cv = new ContentValues();
        cv.put("name", name.trim());
        cv.put("phone_number", phoneNumber.trim());
        cv.put("sort_order", nextOrder);
        return db.insert("buddies", null, cv);
    }

    public void updateBuddy(long id, String name, String phoneNumber) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name.trim());
        cv.put("phone_number", phoneNumber.trim());
        db.update("buddies", cv, "id = ?", new String[]{String.valueOf(id)});
    }

    public void deleteBuddy(long id) {
        SQLiteDatabase db = getWritableDatabase();
        db.delete("buddies", "id = ?", new String[]{String.valueOf(id)});
        // Re-normalize remaining sort orders
        List<Models.Buddy> remaining = getAllBuddiesOrdered();
        List<Models.Buddy> normalized = new ArrayList<>();
        for (int i = 0; i < remaining.size(); i++) {
            normalized.add(remaining.get(i).withSortOrder(i));
        }
        updateBuddyOrder(normalized);
    }

    public void updateBuddyOrder(List<Models.Buddy> ordered) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            for (int i = 0; i < ordered.size(); i++) {
                Models.Buddy b = ordered.get(i);
                ContentValues cv = new ContentValues();
                cv.put("sort_order", i);
                db.update("buddies", cv, "id = ?", new String[]{String.valueOf(b.id)});
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    // --- Buddy contact logs ---

    public void insertBuddyContactLog(String dateIso, long timestampMillis, String actionType, String detail) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("date_iso", dateIso);
        cv.put("timestamp_ms", timestampMillis);
        cv.put("action_type", actionType);
        cv.put("detail", detail);
        db.insert("buddy_contact_logs", null, cv);
    }

    public int getBuddyContactCount() {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery("SELECT COUNT(*) FROM buddy_contact_logs", null)) {
            if (c.moveToFirst()) {
                return c.getInt(0);
            }
            return 0;
        }
    }
}
