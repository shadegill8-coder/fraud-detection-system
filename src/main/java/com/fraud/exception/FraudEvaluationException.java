// src/main/java/com/fraud/exception/FraudEvaluationException.java
package com.fraud.exception;

public class FraudEvaluationException extends RuntimeException {
    public FraudEvaluationException(String message, Throwable cause) {
        super(message, cause);
    }
}