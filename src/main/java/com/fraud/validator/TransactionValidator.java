// src/main/java/com/fraud/validator/TransactionValidator.java
package com.fraud.validator;

import com.fraud.exception.InvalidTransactionException;
import com.fraud.model.Transaction;
import java.math.BigDecimal;
import java.util.Set;

public class TransactionValidator {
    public static final BigDecimal MIN_AMOUNT = new BigDecimal("0.01");
    public static final BigDecimal MAX_AMOUNT = new BigDecimal("1000000.00");
    private static final int MIN_ACCOUNT_LENGTH = 4;
    private static final Set<String> SUPPORTED_CURRENCIES = Set.of("USD", "EUR", "GBP", "PKR");

    public void validate(Transaction tx) {
        if (tx == null) {
            throw new InvalidTransactionException("Transaction must not be null.");
        }
        if (tx.getTransactionId() == null || tx.getTransactionId().isBlank()) {
            throw new InvalidTransactionException("Transaction ID is required.");
        }
        if (tx.getAccountNumber() == null || tx.getAccountNumber().trim().length() < MIN_ACCOUNT_LENGTH) {
            throw new InvalidTransactionException("Invalid account number.");
        }
        if (tx.getAmount() == null
                || tx.getAmount().compareTo(MIN_AMOUNT) < 0
                || tx.getAmount().compareTo(MAX_AMOUNT) > 0) {
            throw new InvalidTransactionException("Transaction amount out of allowed bounds.");
        }
        if (tx.getCurrency() == null || !SUPPORTED_CURRENCIES.contains(tx.getCurrency().toUpperCase())) {
            throw new InvalidTransactionException("Unsupported currency: " + tx.getCurrency());
        }
    }
}