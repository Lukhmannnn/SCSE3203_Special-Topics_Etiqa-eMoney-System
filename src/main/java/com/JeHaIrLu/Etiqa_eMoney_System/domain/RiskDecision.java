package com.JeHaIrLu.Etiqa_eMoney_System.domain;

/** What the Fraud Detection Engine decides for a scored transaction. */
public enum RiskDecision {
    ALLOW("Allowed", "allow"),
    STEP_UP_OTP("OTP required", "otp"),
    HOLD("Temporary hold", "hold");

    private final String label;
    private final String code;

    RiskDecision(String label, String code) {
        this.label = label;
        this.code = code;
    }

    public String getLabel() { return label; }

    /** Short lower-case key used by the CSS (risk-allow, risk-otp, risk-hold). */
    public String getCode() { return code; }
}
