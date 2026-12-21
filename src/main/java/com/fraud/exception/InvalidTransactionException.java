// src/main/java/com/fraud/exception/InvalidTransactionException.java
package com.fraud.exception;

public class InvalidTransactionException extends RuntimeException {
    public InvalidTransactionException(String message) {
        super(message);
    }
}