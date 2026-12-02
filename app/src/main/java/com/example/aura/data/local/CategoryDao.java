package com.example.aura.data.local;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.aura.domain.model.Category;

import java.util.ArrayList;
import java.util.List;

public class CategoryDao {
    private final AppDatabase database;

    public CategoryDao(AppDatabase database) {
        this.database = database;
    }

    public List<Category> getAll() {
        SQLiteDatabase db = database.getReadableDatabase();
        List<Category> results = new ArrayList<>();
        String orderBy = AppDatabase.COL_CATEGORY_IS_DEFAULT + " DESC, " + AppDatabase.COL_CATEGORY_ID + " ASC";
        try (Cursor cursor = db.query(
                AppDatabase.TABLE_CATEGORIES,
                null,
                null,
                null,
                null,
                null,
                orderBy
        )) {
            int idIndex = cursor.getColumnIndexOrThrow(AppDatabase.COL_CATEGORY_ID);
            int nameIndex = cursor.getColumnIndexOrThrow(AppDatabase.COL_CATEGORY_NAME);
            int isDefaultIndex = cursor.getColumnIndexOrThrow(AppDatabase.COL_CATEGORY_IS_DEFAULT);

            while (cursor.moveToNext()) {
                long id = cursor.getLong(idIndex);
                String name = cursor.getString(nameIndex);
                boolean isDefault = cursor.getInt(isDefaultIndex) == 1;
                results.add(new Category(id, name, isDefault));
            }
        }
        return results;
    }

    public boolean exists(String name) {
        SQLiteDatabase db = database.getReadableDatabase();
        try (Cursor cursor = db.query(
                AppDatabase.TABLE_CATEGORIES,
                new String[]{AppDatabase.COL_CATEGORY_ID},
                "LOWER(" + AppDatabase.COL_CATEGORY_NAME + ") = LOWER(?)",
                new String[]{name.trim()},
                null,
                null,
                null,
                "1"
        )) {
            return cursor.moveToFirst();
        }
    }

    public void insert(String name) {
        SQLiteDatabase db = database.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(AppDatabase.COL_CATEGORY_NAME, name.trim());
        values.put(AppDatabase.COL_CATEGORY_IS_DEFAULT, 0);
        db.insertOrThrow(AppDatabase.TABLE_CATEGORIES, null, values);
    }

    public void deleteById(long id) {
        SQLiteDatabase db = database.getWritableDatabase();
        db.delete(
                AppDatabase.TABLE_CATEGORIES,
                AppDatabase.COL_CATEGORY_ID + " = ? AND " + AppDatabase.COL_CATEGORY_IS_DEFAULT + " = 0",
                new String[]{String.valueOf(id)}
        );
    }
}
