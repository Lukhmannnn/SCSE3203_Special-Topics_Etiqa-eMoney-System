package com.JeHaIrLu.Etiqa_eMoney_System.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

/** RMiT compliance report for one reporting period. */
public class ComplianceReport {
    private final LocalDate from;
    private final LocalDate to;
    private final String generatedBy;
    private final LocalDateTime generatedAt;

    private final long auditEntries;
    private final long failedLogins;

    private final String availability;
    private final String avgScreeningTime;
    private final int failedTransactions;

    private final long screened;
    private final long allowed;
    private final long otpRequired;
    private final long held;

    private final Map<String, Long> incidentsByType;
    private final long casesOpened;
    private final long casesFrozen;
    private final long casesReleased;
    private final long casesStillOpen;

    public ComplianceReport(LocalDate from, LocalDate to, String generatedBy, LocalDateTime generatedAt,
                            long auditEntries, long failedLogins, String availability, String avgScreeningTime,
                            int failedTransactions, long screened, long allowed, long otpRequired, long held,
                            Map<String, Long> incidentsByType, long casesOpened, long casesFrozen,
                            long casesReleased, long casesStillOpen) {
        this.from = from;
        this.to = to;
        this.generatedBy = generatedBy;
        this.generatedAt = generatedAt;
        this.auditEntries = auditEntries;
        this.failedLogins = failedLogins;
        this.availability = availability;
        this.avgScreeningTime = avgScreeningTime;
        this.failedTransactions = failedTransactions;
        this.screened = screened;
        this.allowed = allowed;
        this.otpRequired = otpRequired;
        this.held = held;
        this.incidentsByType = incidentsByType;
        this.casesOpened = casesOpened;
        this.casesFrozen = casesFrozen;
        this.casesReleased = casesReleased;
        this.casesStillOpen = casesStillOpen;
    }

    public LocalDate getFrom() { return from; }
    public LocalDate getTo() { return to; }
    public String getGeneratedBy() { return generatedBy; }
    public LocalDateTime getGeneratedAt() { return generatedAt; }
    public long getAuditEntries() { return auditEntries; }
    public long getFailedLogins() { return failedLogins; }
    public String getAvailability() { return availability; }
    public String getAvgScreeningTime() { return avgScreeningTime; }
    public int getFailedTransactions() { return failedTransactions; }
    public long getScreened() { return screened; }
    public long getAllowed() { return allowed; }
    public long getOtpRequired() { return otpRequired; }
    public long getHeld() { return held; }
    public Map<String, Long> getIncidentsByType() { return incidentsByType; }
    public long getCasesOpened() { return casesOpened; }
    public long getCasesFrozen() { return casesFrozen; }
    public long getCasesReleased() { return casesReleased; }
    public long getCasesStillOpen() { return casesStillOpen; }

    /** True when nothing was recorded in the period. */
    public boolean isEmpty() { return auditEntries == 0 && screened == 0 && casesOpened == 0; }
}
