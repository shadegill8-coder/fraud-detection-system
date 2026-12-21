// src/main/java/com/fraud/ai/FraudAiClient.java
package com.fraud.ai;

import com.fraud.model.Transaction;

public interface FraudAiClient {
    double scoreRisk(Transaction transaction);
}