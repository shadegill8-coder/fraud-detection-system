package com.fraud.validator;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.fraud.exception.InvalidTransactionException;
import com.fraud.model.Transaction;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class TransactionValidatorTest {
    private final TransactionValidator validator = new TransactionValidator();

    @Test
    void acceptsBoundaryAmounts_EP_BVA() {
        assertDoesNotThrow(() -> validator.validate(
                new Transaction("T1", "ACC1234", new BigDecimal("0.01"), "USD")));
        assertDoesNotThrow(() -> validator.validate(
                new Transaction("T2", "ACC1234", new BigDecimal("1000000.00"), "USD")));
    }

    @Test
    void rejectsBelowMinAndAboveMax_BVA() {
        assertThrows(InvalidTransactionException.class, () -> validator.validate(
                new Transaction("T3", "ACC1234", new BigDecimal("0.00"), "USD")));
        assertThrows(InvalidTransactionException.class, () -> validator.validate(
                new Transaction("T4", "ACC1234", new BigDecimal("1000000.01"), "USD")));
    }

    @Test
    void rejectsInvalidAccountAndCurrency() {
        assertThrows(InvalidTransactionException.class, () -> validator.validate(
                new Transaction("T5", "12", new BigDecimal("50.00"), "USD")));
        assertThrows(InvalidTransactionException.class, () -> validator.validate(
                new Transaction("T6", "ACC1234", new BigDecimal("50.00"), "ZZZ")));
    }
}