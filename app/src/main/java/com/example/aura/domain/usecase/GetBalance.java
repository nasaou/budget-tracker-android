package com.example.aura.domain.usecase;

import com.example.aura.domain.model.Transaction;
import com.example.aura.domain.model.TransactionType;
import com.example.aura.domain.repository.TransactionRepository;

import java.util.List;

public class GetBalance {
    private final TransactionRepository transactionRepository;

    public GetBalance(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public double execute() {
        List<Transaction> transactions = transactionRepository.getAll();
        double balance = 0.0;
        for (Transaction transaction : transactions) {
            if (transaction.getType() == TransactionType.INCOME) {
                balance += transaction.getAmount();
            } else if (transaction.getType() == TransactionType.EXPENSE) {
                balance -= transaction.getAmount();
            }
        }
        return balance;
    }
}
