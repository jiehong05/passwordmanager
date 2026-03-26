package my.edu.utar.passwordmanager;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "vaultkey.db";
    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_PASSWORDS = "passwords";
    public static final String COL_ID = "id";
    public static final String COL_SITE = "site_name";
    public static final String COL_USERNAME = "username";
    public static final String COL_PASSWORD = "password";
    public static final String COL_NOTE = "note";
    public static final String COL_FAVORITE = "favorite";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_PASSWORDS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_SITE + " TEXT NOT NULL, " +
                COL_USERNAME + " TEXT NOT NULL, " +
                COL_PASSWORD + " TEXT NOT NULL, " +
                COL_NOTE + " TEXT, " +
                COL_FAVORITE + " INTEGER DEFAULT 0" +
                ")";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PASSWORDS);
        onCreate(db);
    }

    public long insertEntry(PasswordEntry entry) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_SITE, entry.getSiteName());
        values.put(COL_USERNAME, entry.getUsername());
        values.put(COL_PASSWORD, entry.getPassword());
        values.put(COL_NOTE, entry.getNote());
        values.put(COL_FAVORITE, entry.getFavorite());
        return db.insert(TABLE_PASSWORDS, null, values);
    }

    public int updateEntry(PasswordEntry entry) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_SITE, entry.getSiteName());
        values.put(COL_USERNAME, entry.getUsername());
        values.put(COL_PASSWORD, entry.getPassword());
        values.put(COL_NOTE, entry.getNote());
        values.put(COL_FAVORITE, entry.getFavorite());

        return db.update(TABLE_PASSWORDS, values, COL_ID + "=?",
                new String[]{String.valueOf(entry.getId())});
    }

    public int deleteEntry(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_PASSWORDS, COL_ID + "=?", new String[]{String.valueOf(id)});
    }

    public ArrayList<PasswordEntry> getAllEntries(String keyword) {
        ArrayList<PasswordEntry> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor;
        if (keyword == null || keyword.trim().isEmpty()) {
            cursor = db.query(TABLE_PASSWORDS, null, null, null, null, null,
                    COL_FAVORITE + " DESC, " + COL_SITE + " COLLATE NOCASE ASC");
        } else {
            cursor = db.query(TABLE_PASSWORDS, null,
                    COL_SITE + " LIKE ? OR " + COL_USERNAME + " LIKE ?",
                    new String[]{"%" + keyword + "%", "%" + keyword + "%"},
                    null, null,
                    COL_FAVORITE + " DESC, " + COL_SITE + " COLLATE NOCASE ASC");
        }

        if (cursor != null && cursor.moveToFirst()) {
            do {
                PasswordEntry entry = new PasswordEntry();
                entry.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
                entry.setSiteName(cursor.getString(cursor.getColumnIndexOrThrow(COL_SITE)));
                entry.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(COL_USERNAME)));
                entry.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(COL_PASSWORD)));
                entry.setNote(cursor.getString(cursor.getColumnIndexOrThrow(COL_NOTE)));
                entry.setFavorite(cursor.getInt(cursor.getColumnIndexOrThrow(COL_FAVORITE)));
                list.add(entry);
            } while (cursor.moveToNext());

            cursor.close();
        }

        return list;
    }

    public int getEntryCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_PASSWORDS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    public void preloadSampleDataIfEmpty() {
        if (getEntryCount() > 0) {
            return;
        }

        insertEntry(new PasswordEntry("Google", "student@gmail.com", "Google123", "Recovery email added", 1));
        insertEntry(new PasswordEntry("Facebook", "student_fb", "Facebook123", "Personal account", 0));
        insertEntry(new PasswordEntry("Instagram", "student_insta", "Instagram123", "Social media", 0));
        insertEntry(new PasswordEntry("Shopee", "student_shopee", "Shopee123", "Shopping account", 1));
        insertEntry(new PasswordEntry("UTAR Portal", "studentid123", "Utar123", "University portal", 1));
    }
}