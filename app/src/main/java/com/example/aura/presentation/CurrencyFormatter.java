package com.example.aura.presentation;

import com.example.aura.domain.model.TransactionType;

import java.text.NumberFormat;
import java.util.Locale;

public final class CurrencyFormatter {
    private CurrencyFormatter() {
    }

    public static String formatBalance(double amount) {
        double normalized = Math.abs(amount) < 0.005 ? 0.0 : amount;
        NumberFormat format = NumberFormat.getCurrencyInstance(Locale.US);
        if (normalized < 0) {
            return "-" + format.format(Math.abs(normalized));
        }
        return format.format(normalized);
    }

    public static String formatSignedAmount(double amount, TransactionType type) {
        String formatted = formatPositive(amount);
        if (type == TransactionType.INCOME) {
            return "+" + formatted;
        }
        return "-" + formatted;
    }

    public static String formatPositive(double amount) {
        double normalized = Math.abs(amount) < 0.005 ? 0.0 : Math.abs(amount);
        return NumberFormat.getCurrencyInstance(Locale.US).format(normalized);
    }
}
