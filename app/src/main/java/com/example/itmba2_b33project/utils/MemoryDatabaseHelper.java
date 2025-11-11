package com.example.itmba2_b33project.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import com.example.itmba2_b33project.models.Memory;
import com.example.itmba2_b33project.models.Trip;
import com.example.itmba2_b33project.models.User;

import java.util.ArrayList;
import java.util.List;

public class MemoryDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "tripbuddy.db";
    private static final int DATABASE_VERSION = 3;

    // Table and columns
    private static final String TABLE_MEMORIES = "memories";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TITLE = "title";
    public static final String COLUMN_NOTE = "note";
    private static final String COLUMN_IMAGE_PATH = "imagePath";
    private static final String COLUMN_AUDIO_PATH = "audioPath";
    public static final String COLUMN_MEM_USER_ID = "userId";

    public static final String TABLE_TRIPS = "trips";
    public static final String COLUMN_TRIP_ID = "tripid";
    public static final String COLUMN_USER_ID = "userid";
    public static final String COLUMN_PLACE = "place";
    public static final String COLUMN_EXPENSE = "expense";
    public static final String COLUMN_ACTIVITY = "activity";



    public MemoryDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsersTable = "CREATE TABLE users (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "full_name TEXT NOT NULL," +
                "email TEXT UNIQUE NOT NULL," +
                "password TEXT NOT NULL" +
                ");";
        db.execSQL(createUsersTable);
        String createTripTable = "CREATE TABLE trips (" +
                "tripid INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "place TEXT, " +
                "expense REAL, " +
                "activity TEXT, " +
                "userid INTEGER, " +
                "FOREIGN KEY(userid) REFERENCES users(id)" +
                ")";
        db.execSQL(createTripTable);


        String createTable = "CREATE TABLE memories (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "title TEXT, " +
                "note TEXT, "+
                "imagePath TEXT, " +
                "audioPath TEXT, "+
                "userId INTEGER, "+
                "FOREIGN KEY(userId) REFERENCES users(id)" +
                ")";
        db.execSQL(createTable);



    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MEMORIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TRIPS);
        db.execSQL("DROP TABLE IF EXISTS users");
        onCreate(db);
    }



    public long addMemory(Memory memory) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_TITLE, memory.getTitle());
        values.put(COLUMN_NOTE, memory.getNote());
        values.put(COLUMN_IMAGE_PATH, memory.getImagePath());
        values.put(COLUMN_AUDIO_PATH, memory.getAudioPath());
        values.put(COLUMN_MEM_USER_ID, memory.getUserId());

        long result = db.insert(TABLE_MEMORIES, null, values);
        db.close();
        return result;
    }


    public long insertTrip(int userId, String place, double expense, String activity) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_ID, userId);
        values.put(COLUMN_PLACE, place);
        values.put(COLUMN_EXPENSE, expense);
        values.put(COLUMN_ACTIVITY, activity);

        long id = db.insert(TABLE_TRIPS, null, values);
        db.close();
        return id;
    }
    public List<Trip> getTripsForUser(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        List<Trip> trips = new ArrayList<>();

        Cursor cursor = db.query(
                TABLE_TRIPS,
                new String[]{COLUMN_PLACE, COLUMN_EXPENSE, COLUMN_ACTIVITY},
                COLUMN_USER_ID + "=?",
                new String[]{String.valueOf(userId)},
                null, null, null
        );

        if (cursor.moveToFirst()) {
            do {
                // destination is stored in "place"
                String destination = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PLACE));

                double expense = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE));

                // activities stored as CSV, split back to list
                String activityCsv = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ACTIVITY));
                List<String> activities = new ArrayList<>();
                if (activityCsv != null && !activityCsv.isEmpty()) {
                    for (String a : activityCsv.split(",\\s*")) {
                        if (!a.isEmpty()) activities.add(a);
                    }
                }

                trips.add(new Trip(destination, activities, expense));
            } while (cursor.moveToNext());
        }

        if (cursor != null) cursor.close();
        db.close();
        return trips;
    }

    public long addUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("full_name", user.getFullName());
        values.put("email", user.getEmail());
        values.put("password", user.getPassword());
        long id = db.insert("users", null, values);
        db.close();
        return id;
    }
    public User getUserByLogin(String loginInput, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query("users",
                null,
                "email=? AND password=?",
                new String[]{loginInput.trim(), password.trim()},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            String fullName = cursor.getString(cursor.getColumnIndexOrThrow("full_name"));
            String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
            String pwd = cursor.getString(cursor.getColumnIndexOrThrow("password"));
            cursor.close();
            db.close();
            return new User(id, fullName, email, pwd);
        }else{
            Log.d("LOGIN", "FAILED: no match for " + loginInput + " / " + password);
        }

        if(cursor != null) cursor.close();
        db.close();
        return null;
    }
    public List<Memory> getMemoriesForUser(int userId) {
        List<Memory> memoryList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.query("memories",
                null,
                COLUMN_MEM_USER_ID + "=?",
                new String[]{String.valueOf(userId)},
                null, null, null);

        if (cursor.moveToFirst()) {
            do {
                Memory memory = new Memory(
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_IMAGE_PATH)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_AUDIO_PATH)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_MEM_USER_ID))
                );
                memoryList.add(memory);
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return memoryList;
    }


}
