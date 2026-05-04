package com.testable;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;

/**
 * Payment handling with an intentional null dereference in {@link #refund(String)}.
 */
public class PaymentProcessor {

    public String processPayment(double amount, String type) {
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
        return switch (type) {
            case "CREDIT" -> "processed:credit:" + amount;
            case "DEBIT" -> "processed:debit:" + amount;
            case "CRYPTO" -> "processed:crypto:" + amount;
            case "BANK_TRANSFER" -> "processed:bank:" + amount;
            default -> throw new IllegalArgumentException("unknown type");
        };
    }

    public double applyDiscount(double amount, String tier) {
        if ("PREMIUM".equals(tier)) {
            return amount * 0.80;
        }
        if ("STANDARD".equals(tier)) {
            return amount * 0.90;
        }
        return amount;
    }

    /**
     * Bug: {@code txId.length()} runs before the null check — SpotBugs reports redundant null test (would-have-been NPE).
     */
    public boolean refund(String txId) {
        int prefixLen = txId.length();
        if (txId == null) {
            return false;
        }
        try {
            String line = new BufferedReader(new StringReader(txId)).readLine();
            return line != null && prefixLen > 0;
        } catch (IOException e) {
            return false;
        }
    }
}
