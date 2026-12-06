package com.JeHaIrLu.Etiqa_eMoney_System.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ReconcileBankStatement {
    private Long id;
    private String bankRef;
    private LocalDate valueDate;
    private BigDecimal debitAmount;
    private String matchState; // UNMATCHED, DISCREPANCY, MATCHED

    public ReconcileBankStatement() {}

    public ReconcileBankStatement(Long id, String bankRef, LocalDate valueDate, BigDecimal debitAmount, String matchState) {
        this.id = id;
        this.bankRef = bankRef;
        this.valueDate = valueDate;
        this.debitAmount = debitAmount;
        this.matchState = matchState;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBankRef() { return bankRef; }
    public void setBankRef(String bankRef) { this.bankRef = bankRef; }

    public LocalDate getValueDate() { return valueDate; }
    public void setValueDate(LocalDate valueDate) { this.valueDate = valueDate; }

    public BigDecimal getDebitAmount() { return debitAmount; }
    public void setDebitAmount(BigDecimal debitAmount) { this.debitAmount = debitAmount; }

    public String getMatchState() { return matchState; }
    public void setMatchState(String matchState) { this.matchState = matchState; }
}