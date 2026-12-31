package com.example.aura.domain.usecase;

import com.example.aura.domain.model.Transaction;
import com.example.aura.domain.repository.TransactionRepository;

public class GetTransactionById {
    private final TransactionRepository transactionRepository;

    public GetTransactionById(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    /** Returns null when the transaction no longer exists. */
    public Transaction execute(long transactionId) {
        if (transactionId <= 0L) {
            return null;
        }
        return transactionRepository.findById(transactionId);
    }
}
