package com.example.group6.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final int DATABASE_VERSION = 1;

    public static final String TABLE_HABITS = "habit_logs";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_TYPE = "activity_type";
    public static final String COLUMN_DATE = "log_date";
    public static final String COLUMN_TIME = "log_time";

    public static final String TABLE_MOOD = "mood_logs";
    public static final String COLUMN_MOOD_VAL = "mood_value";

    public static final String TABLE_FAVORITES = "favorites";
    public static final String COLUMN_WORKOUT_NAME = "workout_name";

    private static final String HABITS_CREATE =
            "CREATE TABLE " + TABLE_HABITS + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_TYPE + " TEXT, " +
                    COLUMN_DATE + " TEXT, " +
                    COLUMN_TIME + " TEXT);";

    private static final String MOOD_CREATE =
            "CREATE TABLE " + TABLE_MOOD + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_MOOD_VAL + " TEXT, " +
                    COLUMN_DATE + " TEXT, " +
                    COLUMN_TIME + " TEXT);";

    private static final String FAVORITES_CREATE =
            "CREATE TABLE " + TABLE_FAVORITES + " (" +
                    COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COLUMN_WORKOUT_NAME + " TEXT UNIQUE);";

    public DatabaseHelper(Context context, String username) {
        super(context, "health_data_" + username + ".db", null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(HABITS_CREATE);
        db.execSQL(MOOD_CREATE);
        db.execSQL(FAVORITES_CREATE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_HABITS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MOOD);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITES);
        onCreate(db);
    }

    public void addFavorite(String workoutName) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_WORKOUT_NAME, workoutName);
        db.insertWithOnConflict(TABLE_FAVORITES, null, values, SQLiteDatabase.CONFLICT_IGNORE);
        db.close();
    }

    public void removeFavorite(String workoutName) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_FAVORITES, COLUMN_WORKOUT_NAME + " = ?", new String[]{workoutName});
        db.close();
    }

    public boolean isFavorite(String workoutName) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_FAVORITES, null, COLUMN_WORKOUT_NAME + " = ?", new String[]{workoutName}, null, null, null);
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    public void addLog(String type, String date, String time) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TYPE, type);
        values.put(COLUMN_DATE, date);
        values.put(COLUMN_TIME, time);
        db.insert(TABLE_HABITS, null, values);
        db.close();
    }

    public void addMoodLog(String mood, String date, String time) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_MOOD_VAL, mood);
        values.put(COLUMN_DATE, date);
        values.put(COLUMN_TIME, time);
        db.insert(TABLE_MOOD, null, values);
        db.close();
    }

    public List<HabitLog> getAllLogs() {
        List<HabitLog> logs = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_HABITS + " ORDER BY id DESC", null);

        if (cursor.moveToFirst()) {
            do {
                HabitLog log = new HabitLog();
                log.setId(cursor.getInt(0));
                log.setActivityType(cursor.getString(1));
                log.setLogDate(cursor.getString(2));
                log.setLogTime(cursor.getString(3));
                logs.add(log);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return logs;
    }

    public boolean hasLoggedToday(String type) {
        String today = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_HABITS + 
                " WHERE " + COLUMN_TYPE + "=? AND " + COLUMN_DATE + "=?", 
                new String[]{type, today});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    public int getDailyStreak() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT DISTINCT " + COLUMN_DATE + " FROM " + TABLE_HABITS + " ORDER BY " + COLUMN_DATE + " DESC", null);
        
        int streak = 0;
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
        Calendar cal = Calendar.getInstance();
        String today = sdf.format(cal.getTime());
        
        cal.add(Calendar.DATE, -1);
        String yesterday = sdf.format(cal.getTime());
        
        Set<String> dates = new HashSet<>();
        if (cursor.moveToFirst()) {
            do {
                dates.add(cursor.getString(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();

        if (dates.contains(today)) {
            streak = 1;
            String checkDate = today;
            Calendar streakCal = Calendar.getInstance();
            while (true) {
                streakCal.add(Calendar.DATE, -1);
                checkDate = sdf.format(streakCal.getTime());
                if (dates.contains(checkDate)) {
                    streak++;
                } else {
                    break;
                }
            }
        } else if (dates.contains(yesterday)) {
            streak = 1;
            String checkDate = yesterday;
            Calendar streakCal = Calendar.getInstance();
            streakCal.add(Calendar.DATE, -1);
            while (true) {
                streakCal.add(Calendar.DATE, -1);
                checkDate = sdf.format(streakCal.getTime());
                if (dates.contains(checkDate)) {
                    streak++;
                } else {
                    break;
                }
            }
        }
        
        return streak;
    }

    public void deleteLog(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_HABITS, COLUMN_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void clearAllLogs() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_HABITS, null, null);
        db.delete(TABLE_MOOD, null, null);
        db.delete(TABLE_FAVORITES, null, null);
        db.close();
    }
}
