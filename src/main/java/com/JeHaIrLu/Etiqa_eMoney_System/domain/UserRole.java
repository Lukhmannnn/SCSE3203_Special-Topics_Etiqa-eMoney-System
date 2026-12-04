package com.JeHaIrLu.Etiqa_eMoney_System.domain;

/** Roles used by User Management (role-based access control). */
public enum UserRole {
    CUSTOMER("Customer", "Own wallet, withdrawals, payout tracking, reinvestment and profile"),
    CLAIMS_OFFICER("Claims Officer", "Claim records, payout approvals and claim analysis"),
    FINANCE_OFFICER("Finance Officer", "Payout adjustment, reconciliation and reinvestment analysis"),
    RISK_OFFICER("Risk Officer", "Live monitoring, investigations and compliance reports"),
    ADMINISTRATOR("Administrator", "User roles, account status, claims and the audit log"),
    MANAGEMENT("Management", "Claim report, statistics and trends");




    private final String label;
    private final String access;

    UserRole(String label, String access) {
        this.label = label;
        this.access = access;
    }

    public String getLabel() { return label; }
    public String getAccess() { return access; }
}