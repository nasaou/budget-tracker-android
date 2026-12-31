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
        TransactionValidator.validate(amount, label, category, type);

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
