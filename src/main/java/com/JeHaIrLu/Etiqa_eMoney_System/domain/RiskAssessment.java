package com.JeHaIrLu.Etiqa_eMoney_System.domain;

import java.time.LocalDateTime;
import java.util.List;

/** One transaction after the Fraud Detection Engine has scored it. */
public class RiskAssessment {
    private final String txnRef;
    private final LocalDateTime occurredAt;
    private final String customerName;
    private final String type;
    private final double amount;
    private final int riskScore;
    private RiskDecision decision;
    private String outcome;
    private final List<String> factors;

    public RiskAssessment(String txnRef, LocalDateTime occurredAt, String customerName, String type, double amount,
                          int riskScore, RiskDecision decision, String outcome, List<String> factors) {
        this.txnRef = txnRef;
        this.occurredAt = occurredAt;
        this.customerName = customerName;
        this.type = type;
        this.amount = amount;
        this.riskScore = riskScore;
        this.decision = decision;
        this.outcome = outcome;
        this.factors = factors;
    }

    public String getTxnRef() { return txnRef; }
    public LocalDateTime getOccurredAt() { return occurredAt; }
    public String getCustomerName() { return customerName; }
    public String getType() { return type; }
    public double getAmount() { return amount; }
    public int getRiskScore() { return riskScore; }
    public RiskDecision getDecision() { return decision; }
    public String getOutcome() { return outcome; }
    public List<String> getFactors() { return factors; }

    public void setDecision(RiskDecision decision) { this.decision = decision; }
    public void setOutcome(String outcome) { this.outcome = outcome; }

    /** True when the engine did not simply let the transaction through. */
    public boolean isFlagged() { return decision != RiskDecision.ALLOW; }
}
