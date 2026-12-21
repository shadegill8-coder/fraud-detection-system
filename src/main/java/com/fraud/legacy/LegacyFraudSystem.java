package com.fraud.legacy;

import java.util.ArrayList;
import java.util.List;

public class LegacyFraudSystem {
    public List<String> audit = new ArrayList<>();
    public double lastScore = 0;

    public String process(String txId, String account, double amount, String currency, boolean aiDown) {
        if (txId == null || txId.equals("") || account == null || account.length() < 4) {
            audit.add("BAD:" + txId);
            return "ERROR";
        }
        if (amount <= 0 || amount > 1000000) {
            audit.add("AMT:" + txId);
            return "ERROR";
        }
        double risk = 0;
        if (amount > 10000) risk += 0.4;
        if (!currency.equals("USD") && !currency.equals("EUR")) risk += 0.2;
        if (account.startsWith("X")) risk += 0.3;

        try {
            if (aiDown) {
                throw new RuntimeException("AI timeout");
            }
            risk += 0.1;
        } catch (Exception e) {
            risk = 0; // Swallows failure silently (fail-unsafe)
        }

        lastScore = risk;
        audit.add(txId + ":" + account + ":" + amount + ":" + risk);
        return risk >= 0.7 ? "BLOCK" : "ALLOW";
    }
}