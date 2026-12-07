package com.JeHaIrLu.Etiqa_eMoney_System.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class PayoutTransaction {
    private Long id;
    private String referenceId;
    private String type;   // "Payout" or "Withdrawal"
    private String detail;
    private LocalDateTime createdAt;
    private BigDecimal amount;
    private String status; // "PENDING", "APPROVED", "CANCELLED"

    public PayoutTransaction() {}

    public PayoutTransaction(Long id, String referenceId, String type, String detail,
                             LocalDateTime createdAt, BigDecimal amount, String status) {
        this.id = id;
        this.referenceId = referenceId;
        this.type = type;
        this.detail = detail;
        this.createdAt = createdAt;
        this.amount = amount;
        this.status = status;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getReferenceId() { return referenceId; }
    public void setReferenceId(String referenceId) { this.referenceId = referenceId; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getDetail() { return detail; }
    public void setDetail(String detail) { this.detail = detail; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}