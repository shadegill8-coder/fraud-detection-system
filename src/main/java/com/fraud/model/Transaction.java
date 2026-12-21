// src/main/java/com/fraud/model/Transaction.java
package com.fraud.model;

import java.math.BigDecimal;
import java.util.Objects;

public final class Transaction {
    private final String transactionId;
    private final String accountNumber;
    private final BigDecimal amount;
    private final String currency;

    public Transaction(String transactionId, String accountNumber, BigDecimal amount, String currency) {
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.amount = amount;
        this.currency = currency;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getCurrency() {
        return currency;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Transaction that)) return false;
        return Objects.equals(transactionId, that.transactionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(transactionId);
    }
}