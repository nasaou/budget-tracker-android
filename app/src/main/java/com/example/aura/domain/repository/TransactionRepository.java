package com.example.aura.domain.repository;

import com.example.aura.domain.model.Transaction;

import java.util.List;

public interface TransactionRepository {
    void add(Transaction transaction);

    void update(Transaction transaction);

    boolean deleteById(long transactionId);

    Transaction findById(long transactionId);

    List<Transaction> getAll();
}
