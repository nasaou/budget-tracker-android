package com.example.aura;

import com.example.aura.domain.model.Transaction;
import com.example.aura.domain.repository.TransactionRepository;

import java.util.ArrayList;
import java.util.List;

/** Test double: the real repository's rules, kept in a plain list instead of SQLite. */
class InMemoryTransactionRepository implements TransactionRepository {
    private final List<Transaction> items = new ArrayList<>();
    private long nextId = 1L;

    @Override
    public void add(Transaction transaction) {
        long id = transaction.getId() == 0L ? nextId++ : transaction.getId();
        items.add(new Transaction(
                id,
                transaction.getAmount(),
                transaction.getLabel(),
                transaction.getCategory(),
                transaction.getType(),
                transaction.getTimestamp()
        ));
    }

    @Override
    public void update(Transaction transaction) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getId() == transaction.getId()) {
                items.set(i, transaction);
                return;
            }
        }
        throw new IllegalStateException("Transaction " + transaction.getId() + " no longer exists.");
    }

    @Override
    public boolean deleteById(long transactionId) {
        return items.removeIf(item -> item.getId() == transactionId);
    }

    @Override
    public Transaction findById(long transactionId) {
        for (Transaction item : items) {
            if (item.getId() == transactionId) {
                return item;
            }
        }
        return null;
    }

    @Override
    public List<Transaction> getAll() {
        return new ArrayList<>(items);
    }
}
