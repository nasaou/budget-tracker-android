package com.example.aura.data.local;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.aura.domain.model.Category;
import com.example.aura.domain.model.Transaction;
import com.example.aura.domain.model.TransactionType;

import java.util.ArrayList;
import java.util.List;

public class TransactionDao {
    private final AppDatabase database;

    public TransactionDao(AppDatabase database) {
        this.database = database;
    }

    public void insert(Transaction transaction) {
        SQLiteDatabase db = database.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(AppDatabase.COL_AMOUNT, transaction.getAmount());
        values.put(AppDatabase.COL_LABEL, transaction.getLabel());
        values.put(AppDatabase.COL_CATEGORY, transaction.getCategory().getName());
        values.put(AppDatabase.COL_TYPE, transaction.getType().name());
        values.put(AppDatabase.COL_TIMESTAMP, transaction.getTimestamp());
        db.insertOrThrow(AppDatabase.TABLE_TRANSACTIONS, null, values);
    }

    public List<Transaction> getAllNewestFirst() {
        SQLiteDatabase db = database.getReadableDatabase();
        List<Transaction> results = new ArrayList<>();
        String orderBy = AppDatabase.COL_TIMESTAMP + " DESC, " + AppDatabase.COL_ID + " DESC";
        try (Cursor cursor = db.query(
                AppDatabase.TABLE_TRANSACTIONS,
                null,
                null,
                null,
                null,
                null,
                orderBy
        )) {
            int idIndex = cursor.getColumnIndexOrThrow(AppDatabase.COL_ID);
            int amountIndex = cursor.getColumnIndexOrThrow(AppDatabase.COL_AMOUNT);
            int labelIndex = cursor.getColumnIndexOrThrow(AppDatabase.COL_LABEL);
            int categoryIndex = cursor.getColumnIndexOrThrow(AppDatabase.COL_CATEGORY);
            int typeIndex = cursor.getColumnIndexOrThrow(AppDatabase.COL_TYPE);
            int timestampIndex = cursor.getColumnIndexOrThrow(AppDatabase.COL_TIMESTAMP);

            while (cursor.moveToNext()) {
                long id = cursor.getLong(idIndex);
                double amount = cursor.getDouble(amountIndex);
                String label = cursor.getString(labelIndex);
                Category category = Category.fromStoredValue(cursor.getString(categoryIndex));
                TransactionType type = TransactionType.valueOf(cursor.getString(typeIndex));
                long timestamp = cursor.getLong(timestampIndex);

                results.add(new Transaction(id, amount, label, category, type, timestamp));
            }
        }
        return results;
    }
}
