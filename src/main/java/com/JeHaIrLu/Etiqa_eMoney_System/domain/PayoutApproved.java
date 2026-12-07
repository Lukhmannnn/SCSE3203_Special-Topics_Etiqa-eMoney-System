package com.JeHaIrLu.Etiqa_eMoney_System.domain;

import java.math.BigDecimal;

public class PayoutApproved {
    private Long id;
    private String claimNumber;
    private String description;
    private BigDecimal approvedAmount;

    public PayoutApproved(Long id, String claimNumber, String description, BigDecimal approvedAmount) {
        this.id = id;
        this.claimNumber = claimNumber;
        this.description = description;
        this.approvedAmount = approvedAmount;
    }

    public Long getId() { return id; }
    public String getClaimNumber() { return claimNumber; }
    public String getDescription() { return description; }
    public BigDecimal getApprovedAmount() { return approvedAmount; }
}