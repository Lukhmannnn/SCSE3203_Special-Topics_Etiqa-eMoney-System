package com.JeHaIrLu.Etiqa_eMoney_System.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ReconcileTransaction {
    private Long id;
    private String refId;
    private LocalDate date;
    private BigDecimal amount;
    private String matchState; // UNMATCHED, DISCREPANCY, MATCHED

    public ReconcileTransaction() {}

    public ReconcileTransaction(Long id, String refId, LocalDate date, BigDecimal amount, String matchState) {
        this.id = id;
        this.refId = refId;
        this.date = date;
        this.amount = amount;
        this.matchState = matchState;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRefId() { return refId; }
    public void setRefId(String refId) { this.refId = refId; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getMatchState() { return matchState; }
    public void setMatchState(String matchState) { this.matchState = matchState; }
}