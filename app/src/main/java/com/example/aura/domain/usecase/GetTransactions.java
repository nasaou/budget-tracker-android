package com.example.aura.domain.usecase;

import com.example.aura.domain.model.Transaction;
import com.example.aura.domain.repository.TransactionRepository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GetTransactions {
    private final TransactionRepository transactionRepository;

    public GetTransactions(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public List<Transaction> execute() {
        List<Transaction> transactions = new ArrayList<>(transactionRepository.getAll());
        transactions.sort((a, b) -> {
            int timestampCompare = Long.compare(b.getTimestamp(), a.getTimestamp());
            if (timestampCompare != 0) {
                return timestampCompare;
            }
            return Long.compare(b.getId(), a.getId());
        });
        return transactions;
    }

    public List<Transaction> executeRecent(int limit) {
        if (limit <= 0) {
            return Collections.emptyList();
        }
        List<Transaction> all = execute();
        if (all.size() <= limit) {
            return all;
        }
        return new ArrayList<>(all.subList(0, limit));
    }
}
