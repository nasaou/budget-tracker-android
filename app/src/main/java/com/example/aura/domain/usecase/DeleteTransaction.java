package com.example.aura.domain.usecase;

import com.example.aura.domain.repository.TransactionRepository;

public class DeleteTransaction {
    private final TransactionRepository transactionRepository;

    public DeleteTransaction(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    /** Returns true when the transaction was stored and is now gone. */
    public boolean execute(long transactionId) {
        if (transactionId <= 0L) {
            throw new IllegalArgumentException("A saved transaction id is required to delete.");
        }
        return transactionRepository.deleteById(transactionId);
    }
}
