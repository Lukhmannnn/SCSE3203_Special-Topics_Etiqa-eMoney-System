package com.JeHaIrLu.Etiqa_eMoney_System.domain;

public enum UserStatus {
    ACTIVE("Active"),
    SUSPENDED("Suspended");

    private final String label;

    UserStatus(String label) {
        this.label = label;
    }

    public String getLabel() { return label; }
}

