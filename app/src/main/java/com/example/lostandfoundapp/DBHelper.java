package com.example.lostandfoundapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DBHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "lostfound.db";
    private static final int DB_VERSION = 2;
    public static final String TABLE = "items";

    public DBHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE + " (" +
            "id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "type TEXT," +
            "title TEXT," +
            "description TEXT," +
            "date TEXT," +
            "location TEXT," +
            "latitude REAL," +
            "longitude REAL)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE);
        onCreate(db);
    }

    public void insertItem(String type, String title, String desc,
                           String date, String location, double lat, double lng) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("type", type);
        cv.put("title", title);
        cv.put("description", desc);
        cv.put("date", date);
        cv.put("location", location);
        cv.put("latitude", lat);
        cv.put("longitude", lng);
        db.insert(TABLE, null, cv);
        db.close();
    }

    public Cursor getAllItems() {
        return getReadableDatabase().rawQuery("SELECT * FROM " + TABLE, null);
    }
}
