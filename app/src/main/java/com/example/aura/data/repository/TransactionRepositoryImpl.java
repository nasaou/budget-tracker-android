package com.example.aura.data.repository;

import com.example.aura.data.local.TransactionDao;
import com.example.aura.domain.model.Transaction;
import com.example.aura.domain.repository.TransactionRepository;

import java.util.List;

public class TransactionRepositoryImpl implements TransactionRepository {
    private final TransactionDao transactionDao;

    public TransactionRepositoryImpl(TransactionDao transactionDao) {
        this.transactionDao = transactionDao;
    }

    @Override
    public void add(Transaction transaction) {
        transactionDao.insert(transaction);
    }

    @Override
    public void update(Transaction transaction) {
        transactionDao.update(transaction);
    }

    @Override
    public boolean deleteById(long transactionId) {
        return transactionDao.deleteById(transactionId);
    }

    @Override
    public Transaction findById(long transactionId) {
        return transactionDao.findById(transactionId);
    }

    @Override
    public List<Transaction> getAll() {
        return transactionDao.getAllNewestFirst();
    }
}
