package com.example.izhik_rgr;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "adaptation_requests.db";
    private static final int DATABASE_VERSION = 2;
    private static final String DEFAULT_RESPONSIBLE_EMAIL = "accessibility@nstu.ru";
    private static final String LEGACY_EXAMPLE_DOMAIN = "example" + ".com";

    public static final String TABLE_REQUESTS = "requests";
    public static final String COL_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_USER_CATEGORY = "userCategory";
    public static final String COL_PROBLEM_TYPE = "problemType";
    public static final String COL_DESCRIPTION = "description";
    public static final String COL_SITE_URL = "siteUrl";
    public static final String COL_RESPONSIBLE_EMAIL = "responsibleEmail";
    public static final String COL_STATUS = "status";
    public static final String COL_PRIORITY = "priority";
    public static final String COL_LATITUDE = "latitude";
    public static final String COL_LONGITUDE = "longitude";
    public static final String COL_CREATED_AT = "createdAt";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_REQUESTS + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TITLE + " TEXT NOT NULL, " +
                COL_USER_CATEGORY + " TEXT NOT NULL, " +
                COL_PROBLEM_TYPE + " TEXT NOT NULL, " +
                COL_DESCRIPTION + " TEXT NOT NULL, " +
                COL_SITE_URL + " TEXT, " +
                COL_RESPONSIBLE_EMAIL + " TEXT NOT NULL, " +
                COL_STATUS + " TEXT NOT NULL, " +
                COL_PRIORITY + " TEXT NOT NULL, " +
                COL_LATITUDE + " REAL NOT NULL, " +
                COL_LONGITUDE + " REAL NOT NULL, " +
                COL_CREATED_AT + " TEXT NOT NULL" +
                ")");
        seedRequests(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_REQUESTS +
                    " ADD COLUMN " + COL_RESPONSIBLE_EMAIL +
                    " TEXT NOT NULL DEFAULT '" + DEFAULT_RESPONSIBLE_EMAIL + "'");

            ContentValues values = new ContentValues();
            values.put(COL_SITE_URL, "https://www.nstu.ru/");
            db.update(
                    TABLE_REQUESTS,
                    values,
                    COL_SITE_URL + " LIKE ?",
                    new String[]{"%" + LEGACY_EXAMPLE_DOMAIN + "%"}
            );
        }
    }

    public long insertRequest(AdaptationRequest request) {
        return getWritableDatabase().insert(TABLE_REQUESTS, null, toValues(request));
    }

    public List<AdaptationRequest> getRequests(String statusFilter) {
        List<AdaptationRequest> requests = new ArrayList<>();
        String selection = null;
        String[] args = null;

        if (statusFilter != null) {
            selection = COL_STATUS + " = ?";
            args = new String[]{statusFilter};
        }

        try (Cursor cursor = getReadableDatabase().query(
                TABLE_REQUESTS,
                null,
                selection,
                args,
                null,
                null,
                COL_ID + " DESC"
        )) {
            while (cursor.moveToNext()) {
                requests.add(fromCursor(cursor));
            }
        }

        return requests;
    }

    public AdaptationRequest getRequest(long id) {
        try (Cursor cursor = getReadableDatabase().query(
                TABLE_REQUESTS,
                null,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)},
                null,
                null,
                null
        )) {
            if (cursor.moveToFirst()) {
                return fromCursor(cursor);
            }
        }
        return null;
    }

    public void updateStatus(long id, String status) {
        ContentValues values = new ContentValues();
        values.put(COL_STATUS, status);
        getWritableDatabase().update(
                TABLE_REQUESTS,
                values,
                COL_ID + " = ?",
                new String[]{String.valueOf(id)}
        );
    }

    public Map<String, Integer> getStatusCounts() {
        Map<String, Integer> counts = new HashMap<>();
        counts.put(AdaptationRequest.STATUS_NEW, 0);
        counts.put(AdaptationRequest.STATUS_IN_PROGRESS, 0);
        counts.put(AdaptationRequest.STATUS_RESOLVED, 0);

        try (Cursor cursor = getReadableDatabase().rawQuery(
                "SELECT " + COL_STATUS + ", COUNT(*) FROM " + TABLE_REQUESTS +
                        " GROUP BY " + COL_STATUS,
                null
        )) {
            while (cursor.moveToNext()) {
                counts.put(cursor.getString(0), cursor.getInt(1));
            }
        }

        return counts;
    }

    private ContentValues toValues(AdaptationRequest request) {
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, request.getTitle());
        values.put(COL_USER_CATEGORY, request.getUserCategory());
        values.put(COL_PROBLEM_TYPE, request.getProblemType());
        values.put(COL_DESCRIPTION, request.getDescription());
        values.put(COL_SITE_URL, request.getSiteUrl());
        values.put(COL_RESPONSIBLE_EMAIL, request.getResponsibleEmail());
        values.put(COL_STATUS, request.getStatus());
        values.put(COL_PRIORITY, request.getPriority());
        values.put(COL_LATITUDE, request.getLatitude());
        values.put(COL_LONGITUDE, request.getLongitude());
        values.put(COL_CREATED_AT, request.getCreatedAt());
        return values;
    }

    private AdaptationRequest fromCursor(Cursor cursor) {
        return new AdaptationRequest(
                cursor.getLong(cursor.getColumnIndexOrThrow(COL_ID)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_TITLE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_CATEGORY)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_PROBLEM_TYPE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DESCRIPTION)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_SITE_URL)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_RESPONSIBLE_EMAIL)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_STATUS)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_PRIORITY)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LATITUDE)),
                cursor.getDouble(cursor.getColumnIndexOrThrow(COL_LONGITUDE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_CREATED_AT))
        );
    }

    private void seedRequests(SQLiteDatabase db) {
        insertSeed(db, "Увеличить контраст личного кабинета",
                "Слабовидящие",
                "Низкий контраст",
                "На странице профиля серый текст сливается с фоном. Требуется контрастная схема и более заметные кнопки.",
                "https://www.nstu.ru/",
                "accessibility@nstu.ru",
                AdaptationRequest.STATUS_NEW,
                "Высокий",
                55.030199,
                82.920430);

        insertSeed(db, "Упростить форму записи на прием",
                "Пожилые",
                "Сложная навигация",
                "Форма содержит много шагов и непонятные подписи. Нужны короткие инструкции и крупные элементы управления.",
                "https://www.nstu.ru/",
                "support@nstu.ru",
                AdaptationRequest.STATUS_IN_PROGRESS,
                "Средний",
                55.041111,
                82.934444);

        insertSeed(db, "Увеличить области нажатия в каталоге",
                "Пользователи с моторными ограничениями",
                "Маленькие области нажатия",
                "Ссылки и кнопки фильтров слишком маленькие. Требуется увеличить отступы и добавить явные состояния фокуса.",
                "https://www.nstu.ru/",
                "web@nstu.ru",
                AdaptationRequest.STATUS_RESOLVED,
                "Средний",
                55.018803,
                82.933952);

        insertSeed(db, "Переписать подсказки в настройках",
                "Пользователи с когнитивными особенностями",
                "Непонятные тексты и подсказки",
                "Тексты настроек перегружены терминами. Нужны простые формулировки и примеры.",
                "https://www.nstu.ru/",
                "info@nstu.ru",
                AdaptationRequest.STATUS_NEW,
                "Низкий",
                55.008353,
                82.935733);
    }

    private void insertSeed(
            SQLiteDatabase db,
            String title,
            String category,
            String problemType,
            String description,
            String siteUrl,
            String responsibleEmail,
            String status,
            String priority,
            double latitude,
            double longitude
    ) {
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, title);
        values.put(COL_USER_CATEGORY, category);
        values.put(COL_PROBLEM_TYPE, problemType);
        values.put(COL_DESCRIPTION, description);
        values.put(COL_SITE_URL, siteUrl);
        values.put(COL_RESPONSIBLE_EMAIL, responsibleEmail);
        values.put(COL_STATUS, status);
        values.put(COL_PRIORITY, priority);
        values.put(COL_LATITUDE, latitude);
        values.put(COL_LONGITUDE, longitude);
        values.put(COL_CREATED_AT, now());
        db.insert(TABLE_REQUESTS, null, values);
    }

    public static String now() {
        return new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault()).format(new Date());
    }
}
