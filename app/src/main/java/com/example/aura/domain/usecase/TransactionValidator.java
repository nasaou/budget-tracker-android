package com.example.aura.domain.usecase;

import com.example.aura.domain.model.Category;
import com.example.aura.domain.model.TransactionType;

/**
 * The field rules shared by AddTransaction and UpdateTransaction. Keeping them in one
 * place means a new transaction and an edited one are accepted or rejected identically.
 */
final class TransactionValidator {
    private TransactionValidator() {
    }

    static void validate(double amount, String label, Category category, TransactionType type) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero.");
        }
        if (label == null || label.trim().isEmpty()) {
            throw new IllegalArgumentException("Label must not be empty.");
        }
        if (category == null) {
            throw new IllegalArgumentException("Category must not be null.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Transaction type must not be null.");
        }
    }
}
