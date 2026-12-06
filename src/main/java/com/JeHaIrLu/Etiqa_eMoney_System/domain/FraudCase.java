package com.JeHaIrLu.Etiqa_eMoney_System.domain;

import java.time.LocalDateTime;
import java.util.List;

/** Fraud investigation case file opened when an account is isolated. */
public class FraudCase {
    private final String caseId;
    private final String customerName;
    private final String email;
    private final String incidentType;
    private final String trigger;
    private final int riskScore;
    private CaseStatus status;
    private final LocalDateTime openedAt;
    private LocalDateTime resolvedAt;
    private String resolvedBy;
    private String remark;
    private final int failedAttempts;
    private final List<String> locations;
    private final List<String> devices;
    private final List<CaseEvent> events;

    public FraudCase(String caseId, String customerName, String email, String incidentType, String trigger,
                     int riskScore, CaseStatus status, LocalDateTime openedAt, int failedAttempts,
                     List<String> locations, List<String> devices, List<CaseEvent> events) {
        this.caseId = caseId;
        this.customerName = customerName;
        this.email = email;
        this.incidentType = incidentType;
        this.trigger = trigger;
        this.riskScore = riskScore;
        this.status = status;
        this.openedAt = openedAt;
        this.failedAttempts = failedAttempts;
        this.locations = locations;
        this.devices = devices;
        this.events = events;
    }

    public String getCaseId() { return caseId; }
    public String getCustomerName() { return customerName; }
    public String getEmail() { return email; }
    public String getIncidentType() { return incidentType; }
    public String getTrigger() { return trigger; }
    public int getRiskScore() { return riskScore; }
    public CaseStatus getStatus() { return status; }
    public LocalDateTime getOpenedAt() { return openedAt; }
    public LocalDateTime getResolvedAt() { return resolvedAt; }
    public String getResolvedBy() { return resolvedBy; }
    public String getRemark() { return remark; }
    public int getFailedAttempts() { return failedAttempts; }
    public List<String> getLocations() { return locations; }
    public List<String> getDevices() { return devices; }
    public List<CaseEvent> getEvents() { return events; }

    public boolean isOpen() { return status == CaseStatus.OPEN; }

    /** Records the risk officer's decision (frozen or released). */
    public void resolve(CaseStatus newStatus, String officer, String remark, LocalDateTime when) {
        this.status = newStatus;
        this.resolvedBy = officer;
        this.remark = remark;
        this.resolvedAt = when;
    }
}
