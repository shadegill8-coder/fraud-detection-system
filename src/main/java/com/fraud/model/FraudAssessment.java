// src/main/java/com/fraud/model/FraudAssessment.java
package com.fraud.model;

public record FraudAssessment(String decision, double riskScore, String reason) {
    public static final String ALLOW = "ALLOW";
    public static final String REVIEW = "REVIEW";
    public static final String BLOCK = "BLOCK";
}