package com.example.tra_wel;
import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Информация о базе данных
    private static final String DATABASE_NAME = "TraWel.db";
    private static final int DATABASE_VERSION = 1;

    // Таблица пользователей
    public static final String TABLE_USERS = "users";
    public static final String COLUMN_USER_ID = "user_id";
    public static final String COLUMN_USERNAME = "username";
    public static final String COLUMN_PASSWORD = "password";

    // Таблица выбранных городов
    public static final String TABLE_USER_CITIES = "user_cities";
    public static final String COLUMN_UC_ID = "uc_id";

    // Таблица событий (избранные)
    public static final String TABLE_FAVORITE_EVENTS = "favorite_events";
    public static final String COLUMN_EVENT_ID = "event_id";
    public static final String COLUMN_EVENT_TITLE = "event_title";
    public static final String COLUMN_EVENT_TYPE = "event_type";
    public static final String COLUMN_EVENT_LOCATION = "event_location";
    public static final String COLUMN_EVENT_DATE = "event_date";
    public static final String COLUMN_EVENT_TIME = "event_time";

    // Таблица воспоминаний
    public static final String TABLE_MEMORIES = "memories";
    public static final String COLUMN_MEMORY_ID = "memory_id";
    public static final String COLUMN_MEMORY_NOTE = "memory_note";
    public static final String COLUMN_MEMORY_DATE = "memory_date";
    public static final String COLUMN_PHOTO_PATHS = "photo_paths";

    // SQL для создания таблиц
    private static final String CREATE_TABLE_USERS =
            "CREATE TABLE " + TABLE_USERS + "(" +
                    COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COLUMN_USERNAME + " TEXT UNIQUE NOT NULL," +
                    COLUMN_PASSWORD + " TEXT NOT NULL" +
                    ")";

    private static final String CREATE_TABLE_USER_CITIES =
            "CREATE TABLE " + TABLE_USER_CITIES + "(" +
                    COLUMN_UC_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COLUMN_USER_ID + " INTEGER," +
                    COLUMN_EVENT_TITLE + " TEXT," +
                    "FOREIGN KEY(" + COLUMN_USER_ID + ") REFERENCES " +
                    TABLE_USERS + "(" + COLUMN_USER_ID + ")" +
                    ")";

    private static final String CREATE_TABLE_FAVORITE_EVENTS =
            "CREATE TABLE " + TABLE_FAVORITE_EVENTS + "(" +
                    COLUMN_EVENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COLUMN_USER_ID + " INTEGER," +
                    COLUMN_EVENT_TITLE + " TEXT NOT NULL," +
                    COLUMN_EVENT_TYPE + " TEXT," +
                    COLUMN_EVENT_LOCATION + " TEXT," +
                    COLUMN_EVENT_DATE + " TEXT," +
                    COLUMN_EVENT_TIME + " TEXT," +
                    "FOREIGN KEY(" + COLUMN_USER_ID + ") REFERENCES " +
                    TABLE_USERS + "(" + COLUMN_USER_ID + ")" +
                    ")";

    private static final String CREATE_TABLE_MEMORIES =
            "CREATE TABLE " + TABLE_MEMORIES + "(" +
                    COLUMN_MEMORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                    COLUMN_USER_ID + " INTEGER," +
                    COLUMN_MEMORY_NOTE + " TEXT," +
                    COLUMN_MEMORY_DATE + " TEXT," +
                    COLUMN_PHOTO_PATHS + " TEXT," +
                    "FOREIGN KEY(" + COLUMN_USER_ID + ") REFERENCES " +
                    TABLE_USERS + "(" + COLUMN_USER_ID + ")" +
                    ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        // Создаем все таблицы
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_USER_CITIES);
        db.execSQL(CREATE_TABLE_FAVORITE_EVENTS);
        db.execSQL(CREATE_TABLE_MEMORIES);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Удаляем старые таблицы при обновлении
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER_CITIES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITE_EVENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MEMORIES);
        onCreate(db);
    }

    // ========== МЕТОДЫ ДЛЯ РАБОТЫ С ПОЛЬЗОВАТЕЛЯМИ ==========

    /**
     * Регистрация нового пользователя
     */
    public boolean registerUser(String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USERNAME, username);
        values.put(COLUMN_PASSWORD, password);

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    /**
     * Проверка логина пользователя
     */
    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_USER_ID};
        String selection = COLUMN_USERNAME + " = ? AND " + COLUMN_PASSWORD + " = ?";
        String[] selectionArgs = {username, password};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs,
                null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    /**
     * Проверка существования пользователя
     */
    public boolean userExists(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_USER_ID};
        String selection = COLUMN_USERNAME + " = ?";
        String[] selectionArgs = {username};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs,
                null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    /**
     * Получение ID пользователя по имени
     */
    public int getUserId(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_USER_ID};
        String selection = COLUMN_USERNAME + " = ?";
        String[] selectionArgs = {username};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs,
                null, null, null);

        if (cursor.moveToFirst()) {
            int userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID));
            cursor.close();
            return userId;
        }
        cursor.close();
        return -1;
    }

    // ========== МЕТОДЫ ДЛЯ РАБОТЫ С ГОРОДАМИ ==========

    /**
     * Сохранение выбранных городов пользователя
     */
    public void saveUserCities(int userId, Set<String> cities) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Сначала удаляем старые города пользователя
        db.delete(TABLE_USER_CITIES, COLUMN_USER_ID + " = ?",
                new String[]{String.valueOf(userId)});

        // Затем добавляем новые
        for (String city : cities) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_USER_ID, userId);
            values.put(COLUMN_EVENT_TITLE, city);
            db.insert(TABLE_USER_CITIES, null, values);
        }
    }

    /**
     * Получение выбранных городов пользователя
     */
    public Set<String> getUserCities(int userId) {
        Set<String> cities = new HashSet<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String[] columns = {COLUMN_EVENT_TITLE};
        String selection = COLUMN_USER_ID + " = ?";
        String[] selectionArgs = {String.valueOf(userId)};

        Cursor cursor = db.query(TABLE_USER_CITIES, columns, selection, selectionArgs,
                null, null, null);

        while (cursor.moveToNext()) {
            String city = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EVENT_TITLE));
            cities.add(city);
        }
        cursor.close();
        return cities;
    }

    // ========== МЕТОДЫ ДЛЯ РАБОТЫ С ИЗБРАННЫМИ СОБЫТИЯМИ ==========

    /**
     * Добавление события в избранное
     */
    public boolean addFavoriteEvent(int userId, String title, String type,
                                    String location, String date, String time) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_ID, userId);
        values.put(COLUMN_EVENT_TITLE, title);
        values.put(COLUMN_EVENT_TYPE, type);
        values.put(COLUMN_EVENT_LOCATION, location);
        values.put(COLUMN_EVENT_DATE, date);
        values.put(COLUMN_EVENT_TIME, time);

        long result = db.insert(TABLE_FAVORITE_EVENTS, null, values);
        return result != -1;
    }

    /**
     * Удаление события из избранного
     */
    public boolean removeFavoriteEvent(int userId, String eventTitle) {
        SQLiteDatabase db = this.getWritableDatabase();
        String whereClause = COLUMN_USER_ID + " = ? AND " + COLUMN_EVENT_TITLE + " = ?";
        String[] whereArgs = {String.valueOf(userId), eventTitle};

        int result = db.delete(TABLE_FAVORITE_EVENTS, whereClause, whereArgs);
        return result > 0;
    }

    /**
     * Проверка, находится ли событие в избранном
     */
    public boolean isEventFavorite(int userId, String eventTitle) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {COLUMN_EVENT_ID};
        String selection = COLUMN_USER_ID + " = ? AND " + COLUMN_EVENT_TITLE + " = ?";
        String[] selectionArgs = {String.valueOf(userId), eventTitle};

        Cursor cursor = db.query(TABLE_FAVORITE_EVENTS, columns, selection, selectionArgs,
                null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count > 0;
    }

    /**
     * Получение всех избранных событий пользователя
     */
    public ArrayList<String> getFavoriteEvents(int userId) {
        ArrayList<String> events = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String[] columns = {COLUMN_EVENT_TITLE, COLUMN_EVENT_TYPE,
                COLUMN_EVENT_LOCATION, COLUMN_EVENT_DATE, COLUMN_EVENT_TIME};
        String selection = COLUMN_USER_ID + " = ?";
        String[] selectionArgs = {String.valueOf(userId)};

        Cursor cursor = db.query(TABLE_FAVORITE_EVENTS, columns, selection, selectionArgs,
                null, null, null);

        while (cursor.moveToNext()) {
            String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EVENT_TITLE));
            String type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EVENT_TYPE));
            String location = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EVENT_LOCATION));
            String date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EVENT_DATE));
            String time = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EVENT_TIME));

            String event = type + ": " + title + "\nМесто: " + location +
                    "\nДата: " + date + " Время: " + time;
            events.add(event);
        }
        cursor.close();
        return events;
    }

    // ========== МЕТОДЫ ДЛЯ РАБОТЫ С ВОСПОМИНАНИЯМИ ==========

    /**
     * Сохранение воспоминаний
     */
    public boolean saveMemory(int userId, String note, String photoPaths) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_ID, userId);
        values.put(COLUMN_MEMORY_NOTE, note);
        values.put(COLUMN_MEMORY_DATE, System.currentTimeMillis());
        values.put(COLUMN_PHOTO_PATHS, photoPaths);

        long result = db.insert(TABLE_MEMORIES, null, values);
        return result != -1;
    }

    /**
     * Получение воспоминаний пользователя
     */
    public ArrayList<String> getMemories(int userId) {
        ArrayList<String> memories = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String[] columns = {COLUMN_MEMORY_NOTE, COLUMN_MEMORY_DATE, COLUMN_PHOTO_PATHS};
        String selection = COLUMN_USER_ID + " = ?";
        String[] selectionArgs = {String.valueOf(userId)};
        String orderBy = COLUMN_MEMORY_DATE + " DESC";

        Cursor cursor = db.query(TABLE_MEMORIES, columns, selection, selectionArgs,
                null, null, orderBy);

        while (cursor.moveToNext()) {
            String note = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_MEMORY_NOTE));
            long date = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_MEMORY_DATE));
            String photos = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHOTO_PATHS));

            String memory = "Заметка: " + note + "\nДата: " +
                    android.text.format.DateFormat.format("dd.MM.yyyy HH:mm", date) +
                    "\nФото: " + (photos != null ? photos.split(",").length : 0) + " шт.";
            memories.add(memory);
        }
        cursor.close();
        return memories;
    }
}