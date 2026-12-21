// src/main/java/com/fraud/audit/AuditLogger.java
package com.fraud.audit;

import com.fraud.model.FraudAssessment;
import com.fraud.model.Transaction;
import java.util.logging.Level;
import java.util.logging.Logger;

public class AuditLogger {
    private static final Logger LOGGER = Logger.getLogger(AuditLogger.class.getName());

    public void logDecision(Transaction tx, FraudAssessment assessment) {
        LOGGER.log(
                Level.INFO,
                "AUDIT tx={0} account={1} decision={2} score={3} reason={4}",
                new Object[] {
                    tx.getTransactionId(),
                    maskAccount(tx.getAccountNumber()),
                    assessment.decision(),
                    assessment.riskScore(),
                    assessment.reason()
                });
    }

    public void logFailure(String txId, String reason) {
        LOGGER.log(Level.WARNING, "AUDIT_FAIL tx={0} reason={1}", new Object[] {txId, reason});
    }

    private String maskAccount(String account) {
        if (account == null || account.length() <= 4) {
            return "****";
        }
        return "****" + account.substring(account.length() - 4);
    }
}