package com.fraud.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.fraud.audit.AuditLogger;
import com.fraud.model.FraudAssessment;
import com.fraud.model.Transaction;
import com.fraud.service.FraudDetectionService;
import com.fraud.validator.TransactionValidator;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class FraudIntegrationTest {

    @Test
    void endToEndPipelineBlocksHighRiskTransaction() {
        FraudDetectionService service = new FraudDetectionService(
                new TransactionValidator(),
                tx -> 0.95,
                new AuditLogger());

        Transaction tx = new Transaction("TX-INT-1", "X998877", new BigDecimal("25000.00"), "USD");
        FraudAssessment assessment = service.evaluate(tx);

        assertEquals(FraudAssessment.BLOCK, assessment.decision());
    }
}