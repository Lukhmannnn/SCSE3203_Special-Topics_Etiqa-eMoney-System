package com.JeHaIrLu.Etiqa_eMoney_System.service;

import com.JeHaIrLu.Etiqa_eMoney_System.domain.AuditEntry;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.CaseEvent;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.CaseStatus;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.ComplianceReport;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.FraudCase;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.RiskAssessment;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.RiskDecision;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.User;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Risk and Fraud Detection business rules and Phase 1 sample data.
 * Phase 2: replace the in-memory lists with DAO calls and feed real transactions into the scoring.
 */
@Service
public class RiskService {

    /** The risk officer on duty (Phase 1 has no sign-in for staff yet). */
    public static final String OFFICER_NAME = "Daniel Tan";

    private static final int FAILED_LOGIN_LIMIT = 5;
    private static final double USUAL_AMOUNT = 500.00;
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    // Score bands: below otpThreshold = allow, otpThreshold to holdThreshold - 1 = OTP, holdThreshold and above = hold.
    private int otpThreshold = 40;
    private int holdThreshold = 70;

    private final List<RiskAssessment> assessments = new ArrayList<>();   // newest first
    private final List<FraudCase> cases = new ArrayList<>();              // newest first
    private final List<AuditEntry> auditLog = new ArrayList<>();          // newest first
    private int txnSequence = 1009;
    private int caseSequence = 5;

    public RiskService() {
        LocalDateTime now = LocalDateTime.now().withSecond(0).withNano(0);

        // ----- scored transactions -----
        assessments.add(new RiskAssessment("TXN-1008", now.minusMinutes(6), "Aisyah Rahman", "Withdrawal", 300.00, 12,
                RiskDecision.ALLOW, "Processed", list("Amount within the usual range", "Known device and location")));
        assessments.add(new RiskAssessment("TXN-1007", now.minusMinutes(14), "Mei Ling Chong", "Withdrawal", 1200.00, 74,
                RiskDecision.HOLD, "On hold", list("Third withdrawal in 10 minutes", "Login from a new device")));
        assessments.add(new RiskAssessment("TXN-1006", now.minusMinutes(33), "Lim Wei Jie", "Reinvestment", 120.00, 8,
                RiskDecision.ALLOW, "Processed", list("Amount within the usual range", "Known device and location")));
        assessments.add(new RiskAssessment("TXN-1005", now.minusMinutes(58), "Siti Nurhaliza", "Withdrawal", 2400.00, 52,
                RiskDecision.STEP_UP_OTP, "OTP verified",
                list("Amount about 5 times the usual withdrawal", "Bank account added 2 days ago")));
        assessments.add(new RiskAssessment("TXN-1004", now.minusHours(2), "Kumar Selvam", "Withdrawal", 9800.00, 91,
                RiskDecision.HOLD, "On hold", list("Amount about 20 times the usual withdrawal",
                "Access from a high-risk location", "Two devices in 10 minutes")));
        assessments.add(new RiskAssessment("TXN-1003", now.minusHours(3), "Ahmad Faizal", "Reinvestment", 250.00, 15,
                RiskDecision.ALLOW, "Processed", list("Amount within the usual range")));
        assessments.add(new RiskAssessment("TXN-1002", now.minusHours(5), "Aisyah Rahman", "Payout", 150.00, 5,
                RiskDecision.ALLOW, "Processed", list("Payout approved by a claims officer")));
        assessments.add(new RiskAssessment("TXN-1001", now.minusDays(1).minusHours(2), "Kumar Selvam", "Payout", 7800.00,
                26, RiskDecision.ALLOW, "Processed", list("Payout approved by a claims officer")));

        // ----- fraud cases -----
        cases.add(new FraudCase("CASE-0004", "Kumar Selvam", "kumar.s@example.com", "Repeated failed logins",
                "6 failed login attempts in 8 minutes", 88, CaseStatus.OPEN, now.minusHours(2).minusMinutes(5), 6,
                list("Johor Bahru, Malaysia (usual)", "Lagos, Nigeria (high-risk)"),
                list("Android phone (known)", "Windows laptop, Chrome (new)"),
                list(new CaseEvent(now.minusHours(2).minusMinutes(13), "Failed login from Lagos, Nigeria (Windows laptop)"),
                        new CaseEvent(now.minusHours(2).minusMinutes(11), "4 more failed logins from the same device"),
                        new CaseEvent(now.minusHours(2).minusMinutes(7), "Withdrawal of RM 9,800.00 attempted and held (TXN-1004)"),
                        new CaseEvent(now.minusHours(2).minusMinutes(5), "Account isolated: logins and withdrawals blocked"),
                        new CaseEvent(now.minusHours(2).minusMinutes(5), "Case file created and the risk team alerted"))));
        cases.add(new FraudCase("CASE-0003", "Mei Ling Chong", "meiling@example.com", "High-risk location access",
                "Login from a high-risk location", 74, CaseStatus.OPEN, now.minusMinutes(20), 1,
                list("Johor Bahru, Malaysia (usual)", "Manila, Philippines (high-risk)"),
                list("iPhone (known)", "Android tablet (new)"),
                list(new CaseEvent(now.minusMinutes(26), "Login from Manila, Philippines on a new device"),
                        new CaseEvent(now.minusMinutes(24), "Three withdrawals within 10 minutes"),
                        new CaseEvent(now.minusMinutes(20), "Account isolated: logins and withdrawals blocked"),
                        new CaseEvent(now.minusMinutes(20), "Case file created and the risk team alerted"))));

        FraudCase frozen = new FraudCase("CASE-0002", "Ahmad Faizal", "ahmad.f@example.com", "Unusual withdrawal pattern",
                "Withdrawals from 3 devices in one hour", 81, CaseStatus.OPEN, now.minusDays(2).minusHours(4), 2,
                list("Kuala Lumpur, Malaysia (usual)"),
                list("Android phone (known)", "Windows laptop (new)", "iPad (new)"),
                list(new CaseEvent(now.minusDays(2).minusHours(4).minusMinutes(9), "Three devices used within 60 minutes"),
                        new CaseEvent(now.minusDays(2).minusHours(4), "Account isolated: logins and withdrawals blocked")));
        frozen.resolve(CaseStatus.FROZEN, OFFICER_NAME, "Customer could not be reached and the devices are unknown.",
                now.minusDays(2).minusHours(2));
        cases.add(frozen);

        FraudCase released = new FraudCase("CASE-0001", "Siti Nurhaliza", "siti.n@example.com", "Repeated failed logins",
                "5 failed login attempts in 6 minutes", 63, CaseStatus.OPEN, now.minusDays(4).minusHours(1), 5,
                list("Shah Alam, Malaysia (usual)"), list("iPhone (known)"),
                list(new CaseEvent(now.minusDays(4).minusHours(1).minusMinutes(6), "5 failed logins on the known iPhone"),
                        new CaseEvent(now.minusDays(4).minusHours(1), "Account isolated: logins and withdrawals blocked")));
        released.resolve(CaseStatus.RELEASED, OFFICER_NAME, "Customer confirmed a forgotten password. Known device and location.",
                now.minusDays(4));
        cases.add(released);

        // ----- audit trail -----
        audit(now.minusMinutes(6), "Fraud Detection Engine", "Transaction scored", "TXN-1008 scored 12, allowed", "Engine", true);
        audit(now.minusMinutes(14), "Fraud Detection Engine", "Transaction held", "TXN-1007 scored 74, temporary hold", "Engine", true);
        audit(now.minusMinutes(20), "Fraud Detection Engine", "Account isolated", "CASE-0003 opened for Mei Ling Chong", "Engine", true);
        audit(now.minusMinutes(26), "Mei Ling Chong", "Login", "Login from Manila, Philippines (new device)", "Manila, Philippines", true);
        audit(now.minusHours(2), "Fraud Detection Engine", "Transaction held", "TXN-1004 scored 91, temporary hold", "Engine", true);
        audit(now.minusHours(2).minusMinutes(5), "Fraud Detection Engine", "Account isolated", "CASE-0004 opened for Kumar Selvam", "Engine", true);
        audit(now.minusHours(2).minusMinutes(13), "Kumar Selvam", "Failed login", "6 failed login attempts", "Lagos, Nigeria", false);
        audit(now.minusHours(7), "Irfan Syahmi", "Role change", "Changed the role of Hafiz Daud to Claims Officer", "Kuala Lumpur, Malaysia", true);
        audit(now.minusDays(1).minusHours(3), "Farah Ismail", "Export", "Exported a reconciliation report", "Kuala Lumpur, Malaysia", true);
        audit(now.minusDays(2).minusHours(2), OFFICER_NAME, "Freeze", "CASE-0002 frozen for Ahmad Faizal", "Kuala Lumpur, Malaysia", true);
        audit(now.minusDays(4), OFFICER_NAME, "Release", "CASE-0001 released for Siti Nurhaliza", "Kuala Lumpur, Malaysia", true);
        audit(now.minusDays(9), "Unknown", "Failed login", "Failed login for kumar.s@example.com", "Unknown location", false);
    }

    // =====================================================================
    // UC1: real-time transaction anomaly detection
    // =====================================================================

    public List<RiskAssessment> searchAssessments(String keyword, String decision) {
        String q = keyword == null ? "" : keyword.trim().toLowerCase();
        return assessments.stream()
                .filter(a -> q.isEmpty()
                        || a.getTxnRef().toLowerCase().contains(q)
                        || a.getCustomerName().toLowerCase().contains(q))
                .filter(a -> decision == null || decision.isBlank() || a.getDecision().name().equalsIgnoreCase(decision))
                .toList();
    }

    public List<RiskAssessment> getAssessmentsFor(String customerName) {
        return assessments.stream().filter(a -> a.getCustomerName().equals(customerName)).toList();
    }

    public RiskAssessment getAssessment(String ref) {
        return assessments.stream().filter(a -> a.getTxnRef().equals(ref)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("We could not find that transaction."));
    }

    public long countScreened() {
        return assessments.size();
    }

    public long countByDecision(RiskDecision decision) {
        return assessments.stream().filter(a -> a.getDecision() == decision).count();
    }

    public int getOtpThreshold() { return otpThreshold; }
    public int getHoldThreshold() { return holdThreshold; }
    public int getFailedLoginLimit() { return FAILED_LOGIN_LIMIT; }

    public void updateThresholds(int otp, int hold) {
        if (otp < 1 || hold > 100 || otp >= hold) {
            throw new IllegalArgumentException("The OTP score must be at least 1 and lower than the hold score, which is at most 100.");
        }
        otpThreshold = otp;
        holdThreshold = hold;
        audit(LocalDateTime.now(), OFFICER_NAME, "Threshold change",
                "Score bands set to OTP from " + otp + " and hold from " + hold, "Kuala Lumpur, Malaysia", true);
    }

    /**
     * Scores one transaction against the customer's usual behaviour.
     * Phase 1 uses simple weights; Phase 2 compares with the customer's stored baseline profile.
     */
    public RiskAssessment scoreTransaction(User customer, String type, double amount, int transactionsLastHour,
                                           int devicesUsed, String location) {
        if (!List.of("Withdrawal", "Payout", "Reinvestment").contains(type)) {
            throw new IllegalArgumentException("Please choose a transaction type.");
        }
        if (amount <= 0) throw new IllegalArgumentException("Please enter an amount above zero.");
        if (transactionsLastHour < 1 || transactionsLastHour > 20) {
            throw new IllegalArgumentException("Transactions in the last hour must be between 1 and 20.");
        }
        if (devicesUsed < 1 || devicesUsed > 5) {
            throw new IllegalArgumentException("Devices used must be between 1 and 5.");
        }
        if (!List.of("USUAL", "NEW", "HIGH_RISK").contains(location)) {
            throw new IllegalArgumentException("Please choose a login location.");
        }

        int score = 0;
        List<String> factors = new ArrayList<>();

        double ratio = amount / USUAL_AMOUNT;
        if (ratio > 6) {
            score += 45;
            factors.add("Amount is more than 6 times the usual amount");
        } else if (ratio > 3) {
            score += 30;
            factors.add("Amount is 3 to 6 times the usual amount");
        } else if (ratio > 1) {
            score += 15;
            factors.add("Amount is above the usual amount");
        } else {
            factors.add("Amount within the usual range");
        }

        if (transactionsLastHour >= 4) {
            score += 25;
            factors.add(transactionsLastHour + " transactions in the last hour");
        } else if (transactionsLastHour >= 2) {
            score += 10;
            factors.add(transactionsLastHour + " transactions in the last hour");
        }

        if (devicesUsed >= 3) {
            score += 25;
            factors.add(devicesUsed + " devices used in the last hour");
        } else if (devicesUsed == 2) {
            score += 15;
            factors.add("2 devices used in the last hour");
        }

        if (location.equals("HIGH_RISK")) {
            score += 30;
            factors.add("Access from a high-risk location");
        } else if (location.equals("NEW")) {
            score += 10;
            factors.add("Access from a new location");
        }

        if (devicesUsed == 1 && location.equals("USUAL")) factors.add("Known device and location");
        score = Math.min(score, 100);

        RiskDecision decision;
        String outcome;
        if (score >= holdThreshold) {
            decision = RiskDecision.HOLD;
            outcome = "On hold";
        } else if (score >= otpThreshold) {
            decision = RiskDecision.STEP_UP_OTP;
            outcome = "OTP required";
        } else {
            decision = RiskDecision.ALLOW;
            outcome = "Processed";
        }

        RiskAssessment assessment = new RiskAssessment("TXN-" + txnSequence++, LocalDateTime.now().withNano(0),
                customer.getFullName(), type, amount, score, decision, outcome, factors);
        assessments.add(0, assessment);

        String category = decision == RiskDecision.HOLD ? "Transaction held"
                : decision == RiskDecision.STEP_UP_OTP ? "OTP requested" : "Transaction scored";
        audit(LocalDateTime.now(), "Fraud Detection Engine", category,
                assessment.getTxnRef() + " scored " + score + ": " + decision.getLabel().toLowerCase(), "Engine", true);
        return assessment;
    }

    // =====================================================================
    // UC3: suspicious activity investigation and account flagging
    // =====================================================================

    public List<FraudCase> searchCases(String status) {
        return cases.stream()
                .filter(c -> status == null || status.isBlank() || c.getStatus().name().equalsIgnoreCase(status))
                .toList();
    }

    public FraudCase getCase(String caseId) {
        return cases.stream().filter(c -> c.getCaseId().equals(caseId)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("We could not find that case."));
    }

    public long countCases(CaseStatus status) {
        return cases.stream().filter(c -> c.getStatus() == status).count();
    }

    public long countAllCases() {
        return cases.size();
    }

    /**
     * Checks a customer's access activity. Isolates the account and opens a case when there are too many failed
     * logins or the access comes from a high-risk location. Returns null when nothing needs to happen.
     */
    public FraudCase checkAccessActivity(User customer, int failedAttempts, String location) {
        if (failedAttempts < 0 || failedAttempts > 50) {
            throw new IllegalArgumentException("Failed attempts must be between 0 and 50.");
        }
        boolean highRisk = "HIGH_RISK".equals(location);
        if (!highRisk && !"USUAL".equals(location) && !"NEW".equals(location)) {
            throw new IllegalArgumentException("Please choose a login location.");
        }
        boolean tooManyFailures = failedAttempts >= FAILED_LOGIN_LIMIT;
        if (!tooManyFailures && !highRisk) return null;

        boolean alreadyOpen = cases.stream()
                .anyMatch(c -> c.isOpen() && c.getCustomerName().equals(customer.getFullName()));
        if (alreadyOpen) {
            throw new IllegalStateException(customer.getFullName() + " already has an open case.");
        }

        LocalDateTime now = LocalDateTime.now().withNano(0);
        String incident = tooManyFailures ? "Repeated failed logins" : "High-risk location access";
        String trigger = tooManyFailures
                ? failedAttempts + " failed login attempts in 10 minutes"
                : "Login from a high-risk location";
        int score = Math.min(100, (tooManyFailures ? 55 : 0) + (highRisk ? 35 : 0) + Math.min(failedAttempts, 10));
        String place = highRisk ? "Lagos, Nigeria (high-risk)" : location.equals("NEW") ? "A new location" : "Usual location";

        List<CaseEvent> events = new ArrayList<>();
        if (failedAttempts > 0) events.add(new CaseEvent(now.minusMinutes(2), failedAttempts + " failed login attempts"));
        if (highRisk) events.add(new CaseEvent(now.minusMinutes(1), "Access attempt from a high-risk location"));
        events.add(new CaseEvent(now, "Account isolated: logins and withdrawals blocked"));
        events.add(new CaseEvent(now, "Case file created and the risk team alerted"));

        FraudCase fraudCase = new FraudCase(String.format("CASE-%04d", caseSequence++), customer.getFullName(),
                customer.getEmail(), incident, trigger, score, CaseStatus.OPEN, now, failedAttempts,
                list(place), list("Device not recognised"), events);
        cases.add(0, fraudCase);
        audit(now, "Fraud Detection Engine", "Account isolated",
                fraudCase.getCaseId() + " opened for " + customer.getFullName(), "Engine", true);
        return fraudCase;
    }

    public FraudCase resolveCase(String caseId, String decision, String remark) {
        FraudCase fraudCase = getCase(caseId);
        if (!fraudCase.isOpen()) {
            throw new IllegalStateException(caseId + " already has a decision.");
        }
        String cleanRemark = remark == null ? "" : remark.trim();
        if (cleanRemark.isEmpty()) {
            throw new IllegalArgumentException("Please enter a remark for your decision.");
        }
        CaseStatus status;
        String category;
        if ("FREEZE".equals(decision)) {
            status = CaseStatus.FROZEN;
            category = "Freeze";
        } else if ("RELEASE".equals(decision)) {
            status = CaseStatus.RELEASED;
            category = "Release";
        } else {
            throw new IllegalArgumentException("Please choose to freeze or release the account.");
        }
        LocalDateTime now = LocalDateTime.now().withNano(0);
        fraudCase.resolve(status, OFFICER_NAME, cleanRemark, now);
        audit(now, OFFICER_NAME, category,
                caseId + " " + (status == CaseStatus.FROZEN ? "frozen" : "released") + " for " + fraudCase.getCustomerName(),
                "Kuala Lumpur, Malaysia", true);
        return fraudCase;
    }

    // =====================================================================
    // UC2: compliance risk reporting and RMiT audit logging
    // =====================================================================

    public List<AuditEntry> searchAudit(LocalDate from, LocalDate to, String user, String category) {
        String u = user == null ? "" : user.trim().toLowerCase();
        return auditLog.stream()
                .filter(e -> inPeriod(e.getTime(), from, to))
                .filter(e -> u.isEmpty() || e.getUser().toLowerCase().contains(u))
                .filter(e -> category == null || category.isBlank() || e.getCategory().equals(category))
                .toList();
    }

    public List<String> getAuditCategories() {
        return auditLog.stream().map(AuditEntry::getCategory).distinct().sorted().toList();
    }

    public ComplianceReport buildReport(LocalDate from, LocalDate to) {
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("The start date must not be after the end date.");
        }
        List<AuditEntry> entries = auditLog.stream().filter(e -> inPeriod(e.getTime(), from, to)).toList();
        List<RiskAssessment> scored = assessments.stream().filter(a -> inPeriod(a.getOccurredAt(), from, to)).toList();
        List<FraudCase> opened = cases.stream().filter(c -> inPeriod(c.getOpenedAt(), from, to)).toList();

        Map<String, Long> incidents = new LinkedHashMap<>();
        for (FraudCase c : opened) incidents.merge(c.getIncidentType(), 1L, Long::sum);

        boolean hasData = !entries.isEmpty() || !scored.isEmpty() || !opened.isEmpty();
        // Availability, screening time and failed transactions are sample values in Phase 1.
        return new ComplianceReport(from, to, OFFICER_NAME, LocalDateTime.now().withNano(0),
                entries.size(),
                entries.stream().filter(e -> e.getCategory().equals("Failed login")).count(),
                hasData ? "99.97%" : "-", hasData ? "0.4 s" : "-", hasData ? 12 : 0,
                scored.size(),
                scored.stream().filter(a -> a.getDecision() == RiskDecision.ALLOW).count(),
                scored.stream().filter(a -> a.getDecision() == RiskDecision.STEP_UP_OTP).count(),
                scored.stream().filter(a -> a.getDecision() == RiskDecision.HOLD).count(),
                incidents,
                opened.size(),
                opened.stream().filter(c -> c.getStatus() == CaseStatus.FROZEN).count(),
                opened.stream().filter(c -> c.getStatus() == CaseStatus.RELEASED).count(),
                opened.stream().filter(FraudCase::isOpen).count());
    }

    /** Phase 1 records the export in the audit trail. Phase 2 also produces the PDF or CSV file. */
    public void recordExport(String format, LocalDate from, LocalDate to) {
        if (!"PDF".equals(format) && !"CSV".equals(format)) {
            throw new IllegalArgumentException("Please choose PDF or CSV.");
        }
        if (from.isAfter(to)) {
            throw new IllegalArgumentException("The start date must not be after the end date.");
        }
        audit(LocalDateTime.now(), OFFICER_NAME, "Export",
                "Exported the RMiT compliance report as " + format + " for " + from.format(DAY) + " to " + to.format(DAY),
                "Kuala Lumpur, Malaysia", true);
    }

    // =====================================================================
    // Helpers
    // =====================================================================

    private void audit(LocalDateTime time, String user, String category, String detail, String source, boolean success) {
        auditLog.add(0, new AuditEntry(time.withNano(0), user, category, detail, source, success));
    }

    private boolean inPeriod(LocalDateTime time, LocalDate from, LocalDate to) {
        LocalDate day = time.toLocalDate();
        return (from == null || !day.isBefore(from)) && (to == null || !day.isAfter(to));
    }

    @SafeVarargs
    private static <T> List<T> list(T... items) {
        return new ArrayList<>(List.of(items));
    }
}
