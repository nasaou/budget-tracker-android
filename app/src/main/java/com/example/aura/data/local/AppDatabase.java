package com.example.aura.data.local;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.aura.domain.model.Category;

public class AppDatabase extends SQLiteOpenHelper {
    public static final String DATABASE_NAME = "aura_budget.db";
    public static final int DATABASE_VERSION = 2;

    public static final String TABLE_TRANSACTIONS = "transactions";
    public static final String COL_ID = "id";
    public static final String COL_AMOUNT = "amount";
    public static final String COL_LABEL = "label";
    public static final String COL_CATEGORY = "category";
    public static final String COL_TYPE = "type";
    public static final String COL_TIMESTAMP = "timestamp";

    public static final String TABLE_CATEGORIES = "categories";
    public static final String COL_CATEGORY_ID = "id";
    public static final String COL_CATEGORY_NAME = "name";
    public static final String COL_CATEGORY_IS_DEFAULT = "is_default";

    private static final String CREATE_TRANSACTIONS_TABLE =
            "CREATE TABLE " + TABLE_TRANSACTIONS + " ("
                    + COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_AMOUNT + " REAL NOT NULL, "
                    + COL_LABEL + " TEXT NOT NULL, "
                    + COL_CATEGORY + " TEXT NOT NULL, "
                    + COL_TYPE + " TEXT NOT NULL, "
                    + COL_TIMESTAMP + " INTEGER NOT NULL"
                    + ")";

    private static final String CREATE_CATEGORIES_TABLE =
            "CREATE TABLE " + TABLE_CATEGORIES + " ("
                    + COL_CATEGORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_CATEGORY_NAME + " TEXT NOT NULL UNIQUE COLLATE NOCASE, "
                    + COL_CATEGORY_IS_DEFAULT + " INTEGER NOT NULL DEFAULT 0"
                    + ")";

    public AppDatabase(Context context) {
        super(context.getApplicationContext(), DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TRANSACTIONS_TABLE);
        db.execSQL(CREATE_CATEGORIES_TABLE);
        seedDefaultCategories(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_CATEGORIES + " ("
                    + COL_CATEGORY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                    + COL_CATEGORY_NAME + " TEXT NOT NULL UNIQUE COLLATE NOCASE, "
                    + COL_CATEGORY_IS_DEFAULT + " INTEGER NOT NULL DEFAULT 0"
                    + ")");
            seedDefaultCategories(db);
            migrateLegacyCategoryNames(db);
        }
    }

    private void seedDefaultCategories(SQLiteDatabase db) {
        for (Category category : Category.DEFAULTS) {
            ContentValues values = new ContentValues();
            values.put(COL_CATEGORY_NAME, category.getName());
            values.put(COL_CATEGORY_IS_DEFAULT, 1);
            db.insertWithOnConflict(TABLE_CATEGORIES, null, values, SQLiteDatabase.CONFLICT_IGNORE);
        }
    }

    private void migrateLegacyCategoryNames(SQLiteDatabase db) {
        for (Category category : Category.DEFAULTS) {
            ContentValues values = new ContentValues();
            values.put(COL_CATEGORY, category.getName());
            db.update(
                    TABLE_TRANSACTIONS,
                    values,
                    COL_CATEGORY + " = ?",
                    new String[]{category.getName().toUpperCase()}
            );
        }
    }
}
