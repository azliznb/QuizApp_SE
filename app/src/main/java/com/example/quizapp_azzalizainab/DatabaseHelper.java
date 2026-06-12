package com.example.quizapp_azzalizainab;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "QuizApp.db";
    private static final int DATABASE_VERSION = 4; // Version augmentée pour le filtrage par utilisateur

    // Users Table
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "ID";
    private static final String COL_USER_EMAIL = "EMAIL";
    private static final String COL_USER_PASSWORD = "PASSWORD";

    // Scores Table
    private static final String TABLE_SCORES = "scores";
    private static final String COL_SCORE_ID = "ID";
    private static final String COL_SCORE_VALUE = "SCORE";
    private static final String COL_SCORE_CATEGORY = "CATEGORY";
    private static final String COL_SCORE_USER_EMAIL = "USER_EMAIL"; // Nouvelle colonne pour filtrer
    private static final String COL_SCORE_DATE = "DATE";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_USERS + " (ID INTEGER PRIMARY KEY AUTOINCREMENT, EMAIL TEXT, PASSWORD TEXT)");
        db.execSQL("CREATE TABLE " + TABLE_SCORES + " (ID INTEGER PRIMARY KEY AUTOINCREMENT, SCORE INTEGER, CATEGORY TEXT, USER_EMAIL TEXT, DATE DATETIME DEFAULT CURRENT_TIMESTAMP)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE " + TABLE_SCORES + " ADD COLUMN " + COL_SCORE_CATEGORY + " TEXT DEFAULT 'Général'");
        }
        if (oldVersion < 4) {
            db.execSQL("ALTER TABLE " + TABLE_SCORES + " ADD COLUMN " + COL_SCORE_USER_EMAIL + " TEXT DEFAULT ''");
        }
    }

    public boolean addUser(String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_USER_EMAIL, email);
        contentValues.put(COL_USER_PASSWORD, password);
        long result = db.insert(TABLE_USERS, null, contentValues);
        return result != -1;
    }

    public void addScore(int score, String category, String userEmail) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_SCORE_VALUE, score);
        values.put(COL_SCORE_CATEGORY, category);
        values.put(COL_SCORE_USER_EMAIL, userEmail);
        db.insert(TABLE_SCORES, null, values);
    }

    public Cursor getAllScores(String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_SCORES + " WHERE " + COL_SCORE_USER_EMAIL + " = ? ORDER BY DATE DESC", new String[]{userEmail});
    }

    public Cursor getRecentScores(int limit, String userEmail) {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_SCORES + " WHERE " + COL_SCORE_USER_EMAIL + " = ? ORDER BY DATE DESC LIMIT " + limit, new String[]{userEmail});
    }
}
