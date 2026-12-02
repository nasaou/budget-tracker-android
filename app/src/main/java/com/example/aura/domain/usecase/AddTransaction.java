package com.example.aura.domain.usecase;

import com.example.aura.domain.model.Category;
import com.example.aura.domain.model.Transaction;
import com.example.aura.domain.model.TransactionType;
import com.example.aura.domain.repository.TransactionRepository;

public class AddTransaction {
    private final TransactionRepository transactionRepository;

    public AddTransaction(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public void execute(double amount, String label, Category category, TransactionType type) {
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

        Transaction transaction = new Transaction(
                0L,
                amount,
                label.trim(),
                category,
                type,
                System.currentTimeMillis()
        );
        transactionRepository.add(transaction);
    }
}
