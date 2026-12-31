package com.example.aura.domain.usecase;

import com.example.aura.domain.model.Transaction;
import com.example.aura.domain.repository.TransactionRepository;

/**
 * Saves the edited version of a transaction that is already stored. The caller passes the
 * whole Transaction, id and original timestamp included, so editing changes what the row
 * says without moving it in the list.
 */
public class UpdateTransaction {
    private final TransactionRepository transactionRepository;

    public UpdateTransaction(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public void execute(Transaction transaction) {
        if (transaction == null || transaction.getId() <= 0L) {
            throw new IllegalArgumentException("A saved transaction id is required to update.");
        }
        TransactionValidator.validate(
                transaction.getAmount(),
                transaction.getLabel(),
                transaction.getCategory(),
                transaction.getType()
        );
        transactionRepository.update(transaction);
    }
}
