// src/main/java/com/fraud/service/FraudDetectionService.java
package com.fraud.service;

import com.fraud.ai.FraudAiClient;
import com.fraud.audit.AuditLogger;
import com.fraud.exception.FraudEvaluationException;
import com.fraud.model.FraudAssessment;
import com.fraud.model.Transaction;
import com.fraud.validator.TransactionValidator;
import java.math.BigDecimal;
import java.util.Objects;

public class FraudDetectionService {
    private static final BigDecimal HIGH_VALUE_THRESHOLD = new BigDecimal("10000.00");
    private static final double BLOCK_THRESHOLD = 0.70;
    private static final double REVIEW_THRESHOLD = 0.40;

    private final TransactionValidator validator;
    private final FraudAiClient aiClient;
    private final AuditLogger auditLogger;

    public FraudDetectionService(
            TransactionValidator validator,
            FraudAiClient aiClient,
            AuditLogger auditLogger) {
        this.validator = Objects.requireNonNull(validator, "validator required");
        this.aiClient = Objects.requireNonNull(aiClient, "aiClient required");
        this.auditLogger = Objects.requireNonNull(auditLogger, "auditLogger required");
    }

    /** Fail-fast on invalid transactions; fail-safe (REVIEW) when AI scoring errors. */
    public FraudAssessment evaluate(Transaction tx) {
        validator.validate(tx);
        assert tx.getAmount() != null : "Validated transaction must have non-null amount";

        double baseHeuristic = calculateHeuristicRisk(tx);
        double aiScore;
        try {
            aiScore = aiClient.scoreRisk(tx);
        } catch (RuntimeException ex) {
            auditLogger.logFailure(tx.getTransactionId(), "AI evaluation failed: " + ex.getMessage());
            FraudAssessment fallback = new FraudAssessment(
                    FraudAssessment.REVIEW,
                    Math.max(baseHeuristic, REVIEW_THRESHOLD),
                    "AI fallback due to evaluation error");
            auditLogger.logDecision(tx, fallback);
            throw new FraudEvaluationException("AI fraud evaluation failed", ex);
        }

        double combinedScore = Math.min(1.0, (baseHeuristic * 0.4) + (aiScore * 0.6));
        FraudAssessment assessment = toAssessment(combinedScore);
        auditLogger.logDecision(tx, assessment);
        return assessment;
    }

    private double calculateHeuristicRisk(Transaction tx) {
        double risk = 0.0;
        if (tx.getAmount().compareTo(HIGH_VALUE_THRESHOLD) >= 0) {
            risk += 0.4;
        }
        if (tx.getAccountNumber().startsWith("X")) {
            risk += 0.3;
        }
        return Math.min(1.0, risk);
    }

    private FraudAssessment toAssessment(double score) {
        if (score >= BLOCK_THRESHOLD) {
            return new FraudAssessment(FraudAssessment.BLOCK, score, "High fraud risk");
        }
        if (score >= REVIEW_THRESHOLD) {
            return new FraudAssessment(FraudAssessment.REVIEW, score, "Moderate fraud risk");
        }
        return new FraudAssessment(FraudAssessment.ALLOW, score, "Low fraud risk");
    }
}