package com.JeHaIrLu.Etiqa_eMoney_System.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OfficerPayout {
    private Long id;
    private String referenceId;
    private String customerName;
    private String customerIc;
    private String claimNumber;
    private String claimDescription;
    private LocalDateTime createdAt;
    private BigDecimal amount;
    private String status; // "PENDING" or "APPROVED"
    private String officerRemarks;
    private LocalDateTime approvedAt;

    public OfficerPayout() {}

    public OfficerPayout(Long id, String referenceId, String customerName, String customerIc,
                         String claimNumber, String claimDescription, LocalDateTime createdAt,
                         BigDecimal amount, String status) {
        this.id = id;
        this.referenceId = referenceId;
        this.customerName = customerName;
        this.customerIc = customerIc;
        this.claimNumber = claimNumber;
        this.claimDescription = claimDescription;
        this.createdAt = createdAt;
        this.amount = amount;
        this.status = status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getReferenceId() { return referenceId; }
    public void setReferenceId(String referenceId) { this.referenceId = referenceId; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getCustomerIc() { return customerIc; }
    public void setCustomerIc(String customerIc) { this.customerIc = customerIc; }

    public String getClaimNumber() { return claimNumber; }
    public void setClaimNumber(String claimNumber) { this.claimNumber = claimNumber; }

    public String getClaimDescription() { return claimDescription; }
    public void setClaimDescription(String claimDescription) { this.claimDescription = claimDescription; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getOfficerRemarks() { return officerRemarks; }
    public void setOfficerRemarks(String officerRemarks) { this.officerRemarks = officerRemarks; }

    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }
}