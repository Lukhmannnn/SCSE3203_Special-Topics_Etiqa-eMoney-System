package com.JeHaIrLu.Etiqa_eMoney_System.domain;

/** Status of a fraud investigation case and what it means for the customer's account. */
public enum CaseStatus {
    OPEN("Open", "Isolated"),
    FROZEN("Frozen", "Frozen"),
    RELEASED("Released", "Active");

    private final String label;
    private final String accountState;

    CaseStatus(String label, String accountState) {
        this.label = label;
        this.accountState = accountState;
    }

    public String getLabel() { return label; }
    public String getAccountState() { return accountState; }
}
