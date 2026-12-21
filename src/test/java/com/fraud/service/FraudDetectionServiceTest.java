package com.fraud.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fraud.ai.FraudAiClient;
import com.fraud.audit.AuditLogger;
import com.fraud.exception.FraudEvaluationException;
import com.fraud.model.FraudAssessment;
import com.fraud.model.Transaction;
import com.fraud.validator.TransactionValidator;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class FraudDetectionServiceTest {

    @Test
    void usesStubAiClientForLowRiskAllow() {
        FraudAiClient stubAi = tx -> 0.10; // Stub double
        AuditLogger auditSpy = spy(new AuditLogger()); // Spy double
        FraudDetectionService service =
                new FraudDetectionService(new TransactionValidator(), stubAi, auditSpy);

        Transaction tx = new Transaction("TX-1", "ACC9876", new BigDecimal("250.00"), "USD");
        FraudAssessment result = service.evaluate(tx);

        assertEquals(FraudAssessment.ALLOW, result.decision());
        verify(auditSpy, times(1)).logDecision(tx, result);
    }

    @Test
    void usesMockAiClientAndHandlesFailureException() {
        FraudAiClient mockAi = mock(FraudAiClient.class); // Mock double
        AuditLogger auditSpy = spy(new AuditLogger());
        Transaction tx = new Transaction("TX-2", "ACC9876", new BigDecimal("500.00"), "USD");
        when(mockAi.scoreRisk(tx)).thenThrow(new RuntimeException("timeout"));

        FraudDetectionService service =
                new FraudDetectionService(new TransactionValidator(), mockAi, auditSpy);

        assertThrows(FraudEvaluationException.class, () -> service.evaluate(tx));
        verify(mockAi, times(1)).scoreRisk(tx);
        verify(auditSpy, times(1)).logFailure("TX-2", "AI evaluation failed: timeout");
    }
}