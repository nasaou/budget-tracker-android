package com.example.aura.domain.model;

public class Transaction {
    private final long id;
    private final double amount;
    private final String label;
    private final Category category;
    private final TransactionType type;
    private final long timestamp;

    public Transaction(
            long id,
            double amount,
            String label,
            Category category,
            TransactionType type,
            long timestamp
    ) {
        this.id = id;
        this.amount = amount;
        this.label = label;
        this.category = category;
        this.type = type;
        this.timestamp = timestamp;
    }

    public long getId() {
        return id;
    }

    public double getAmount() {
        return amount;
    }

    public String getLabel() {
        return label;
    }

    public Category getCategory() {
        return category;
    }

    public TransactionType getType() {
        return type;
    }

    public long getTimestamp() {
        return timestamp;
    }
}
