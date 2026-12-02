package com.example.aura.domain.usecase;

import com.example.aura.domain.model.Category;
import com.example.aura.domain.model.Transaction;
import com.example.aura.domain.model.TransactionType;
import com.example.aura.domain.repository.TransactionRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class GetCategoryTotals {
    private final TransactionRepository transactionRepository;

    public GetCategoryTotals(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public Map<Category, Double> execute() {
        List<Transaction> transactions = transactionRepository.getAll();
        Map<Category, Double> totalsByCategory = new LinkedHashMap<>();
        for (Transaction transaction : transactions) {
            if (transaction.getType() == TransactionType.EXPENSE) {
                Category category = transaction.getCategory();
                Double current = totalsByCategory.get(category);
                double updated = (current == null ? 0.0 : current) + transaction.getAmount();
                totalsByCategory.put(category, updated);
            }
        }
        return totalsByCategory;
    }
}
