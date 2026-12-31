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
        db.insertOrThrow(AppDatabase.TABLE_TRANSACTIONS, null, toValues(transaction));
    }

    /**
     * Overwrites the stored row that has the same id. Throws when that row is gone,
     * so an edit made on a stale screen never silently does nothing.
     */
    public void update(Transaction transaction) {
        SQLiteDatabase db = database.getWritableDatabase();
        int updatedRows = db.update(
                AppDatabase.TABLE_TRANSACTIONS,
                toValues(transaction),
                AppDatabase.COL_ID + " = ?",
                new String[]{String.valueOf(transaction.getId())}
        );
        if (updatedRows == 0) {
            throw new IllegalStateException("Transaction " + transaction.getId() + " no longer exists.");
        }
    }

    /**
     * Returns true only when a row was actually removed, so callers can tell a real
     * delete from an id that was already gone.
     */
    public boolean deleteById(long transactionId) {
        SQLiteDatabase db = database.getWritableDatabase();
        int deletedRows = db.delete(
                AppDatabase.TABLE_TRANSACTIONS,
                AppDatabase.COL_ID + " = ?",
                new String[]{String.valueOf(transactionId)}
        );
        return deletedRows > 0;
    }

    /** Returns null when no transaction has this id. */
    public Transaction findById(long transactionId) {
        SQLiteDatabase db = database.getReadableDatabase();
        try (Cursor cursor = db.query(
                AppDatabase.TABLE_TRANSACTIONS,
                null,
                AppDatabase.COL_ID + " = ?",
                new String[]{String.valueOf(transactionId)},
                null,
                null,
                null,
                "1"
        )) {
            if (!cursor.moveToFirst()) {
                return null;
            }
            return readTransaction(cursor);
        }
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
            while (cursor.moveToNext()) {
                results.add(readTransaction(cursor));
            }
        }
        return results;
    }

    private ContentValues toValues(Transaction transaction) {
        ContentValues values = new ContentValues();
        values.put(AppDatabase.COL_AMOUNT, transaction.getAmount());
        values.put(AppDatabase.COL_LABEL, transaction.getLabel());
        values.put(AppDatabase.COL_CATEGORY, transaction.getCategory().getName());
        values.put(AppDatabase.COL_TYPE, transaction.getType().name());
        values.put(AppDatabase.COL_TIMESTAMP, transaction.getTimestamp());
        return values;
    }

    private Transaction readTransaction(Cursor cursor) {
        long id = cursor.getLong(cursor.getColumnIndexOrThrow(AppDatabase.COL_ID));
        double amount = cursor.getDouble(cursor.getColumnIndexOrThrow(AppDatabase.COL_AMOUNT));
        String label = cursor.getString(cursor.getColumnIndexOrThrow(AppDatabase.COL_LABEL));
        Category category = Category.fromStoredValue(
                cursor.getString(cursor.getColumnIndexOrThrow(AppDatabase.COL_CATEGORY))
        );
        TransactionType type = TransactionType.valueOf(
                cursor.getString(cursor.getColumnIndexOrThrow(AppDatabase.COL_TYPE))
        );
        long timestamp = cursor.getLong(cursor.getColumnIndexOrThrow(AppDatabase.COL_TIMESTAMP));
        return new Transaction(id, amount, label, category, type, timestamp);
    }
}
