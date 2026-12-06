package com.JeHaIrLu.Etiqa_eMoney_System.controller;

import com.JeHaIrLu.Etiqa_eMoney_System.domain.CaseStatus;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.FraudCase;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.RiskAssessment;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.RiskDecision;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.User;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.UserRole;
import com.JeHaIrLu.Etiqa_eMoney_System.service.RiskService;
import com.JeHaIrLu.Etiqa_eMoney_System.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;
import java.util.List;

/**
 * Risk and Fraud Detection Analysis module.
 * UC1 transaction monitoring, UC2 compliance report and audit trail (one page), UC3 fraud cases.
 * All views are officer pages in templates/officer.
 */
@Controller
public class RiskController {

    private final RiskService riskService;
    private final UserService userService;

    public RiskController(RiskService riskService, UserService userService) {
        this.riskService = riskService;
        this.userService = userService;
    }

    private List<User> customers() {
        return userService.getAllUsers().stream()
                .filter(u -> u.getRole() == UserRole.CUSTOMER && u.isActive())
                .toList();
    }

    // =====================================================================
    // UC1: Real-time transaction anomaly detection
    // =====================================================================

    @GetMapping("/risk/monitoring")
    public String monitoring(@RequestParam(value = "decision", required = false) String decision,
                             @RequestParam(value = "q", required = false) String q,
                             Model model) {
        model.addAttribute("assessments", riskService.searchAssessments(q, decision));
        model.addAttribute("decision", decision);
        model.addAttribute("q", q);
        model.addAttribute("screened", riskService.countScreened());
        model.addAttribute("allowedCount", riskService.countByDecision(RiskDecision.ALLOW));
        model.addAttribute("otpCount", riskService.countByDecision(RiskDecision.STEP_UP_OTP));
        model.addAttribute("holdCount", riskService.countByDecision(RiskDecision.HOLD));
        model.addAttribute("otpThreshold", riskService.getOtpThreshold());
        model.addAttribute("holdThreshold", riskService.getHoldThreshold());
        model.addAttribute("customers", customers());
        return "officer/RiskTransactionMonitoring";
    }

    @PostMapping("/risk/monitoring/thresholds")
    public String updateThresholds(@RequestParam(value = "otpThreshold", defaultValue = "0") int otpThreshold,
                                   @RequestParam(value = "holdThreshold", defaultValue = "0") int holdThreshold,
                                   RedirectAttributes redirectAttributes) {
        try {
            riskService.updateThresholds(otpThreshold, holdThreshold);
            redirectAttributes.addFlashAttribute("successMsg",
                    "Score bands saved. New transactions are scored with the new values.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/risk/monitoring";
    }

    /** Demo helper: scores a made-up transaction and shows the engine's decision as an alert on the monitoring page. */
    @PostMapping("/risk/monitoring/score")
    public String scoreTransaction(@RequestParam(value = "customerId", defaultValue = "") String customerId,
                                   @RequestParam(value = "type", defaultValue = "") String type,
                                   @RequestParam(value = "amount", defaultValue = "0") double amount,
                                   @RequestParam(value = "transactionsLastHour", defaultValue = "1") int transactionsLastHour,
                                   @RequestParam(value = "devicesUsed", defaultValue = "1") int devicesUsed,
                                   @RequestParam(value = "location", defaultValue = "") String location,
                                   RedirectAttributes redirectAttributes) {
        try {
            User customer = userService.findById(customerId)
                    .orElseThrow(() -> new IllegalArgumentException("Please choose a customer."));
            RiskAssessment result = riskService.scoreTransaction(customer, type, amount, transactionsLastHour,
                    devicesUsed, location);
            String scored = result.getTxnRef() + " scored " + result.getRiskScore() + ". ";
            switch (result.getDecision()) {
                case STEP_UP_OTP:
                    redirectAttributes.addFlashAttribute("successMsg",
                            scored + "Medium risk, so the customer is asked for an OTP before it goes through.");
                    break;
                case HOLD:
                    redirectAttributes.addFlashAttribute("successMsg",
                            scored + "High risk, so the transaction is put on temporary hold for review.");
                    break;
                default:
                    redirectAttributes.addFlashAttribute("successMsg",
                            scored + "Low risk, so it goes through with no extra step.");
                    break;
            }
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/risk/monitoring";
    }

    // =====================================================================
    // UC3: Suspicious activity investigation and account flagging
    // =====================================================================

    @GetMapping("/risk/cases")
    public String cases(@RequestParam(value = "status", required = false) String status, Model model) {
        model.addAttribute("cases", riskService.searchCases(status));
        model.addAttribute("status", status);
        model.addAttribute("openCount", riskService.countCases(CaseStatus.OPEN));
        model.addAttribute("frozenCount", riskService.countCases(CaseStatus.FROZEN));
        model.addAttribute("releasedCount", riskService.countCases(CaseStatus.RELEASED));
        model.addAttribute("totalCases", riskService.countAllCases());
        model.addAttribute("customers", customers());
        model.addAttribute("failedLoginLimit", riskService.getFailedLoginLimit());
        return "officer/RiskFraudCases";
    }

    /** Demo helper: reports suspicious access for a customer so a case file can be shown. */
    @PostMapping("/risk/cases/check-access")
    public String checkAccess(@RequestParam(value = "customerId", defaultValue = "") String customerId,
                              @RequestParam(value = "failedAttempts", defaultValue = "0") int failedAttempts,
                              @RequestParam(value = "location", defaultValue = "") String location,
                              RedirectAttributes redirectAttributes) {
        try {
            User customer = userService.findById(customerId)
                    .orElseThrow(() -> new IllegalArgumentException("Please choose a customer."));
            FraudCase created = riskService.checkAccessActivity(customer, failedAttempts, location);
            if (created == null) {
                redirectAttributes.addFlashAttribute("successMsg",
                        "No case opened. This activity is below the limit (" + riskService.getFailedLoginLimit()
                                + " failed logins in 10 minutes, or a high-risk location).");
                return "redirect:/risk/cases";
            }
            redirectAttributes.addFlashAttribute("successMsg", created.getCustomerName()
                    + "'s account is isolated and " + created.getCaseId() + " is open for review.");
            return "redirect:/risk/cases/" + created.getCaseId();
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/risk/cases";
        }
    }

    @GetMapping("/risk/cases/{caseId}")
    public String caseDetail(@PathVariable("caseId") String caseId, Model model, RedirectAttributes redirectAttributes) {
        try {
            FraudCase fraudCase = riskService.getCase(caseId);
            model.addAttribute("fraudCase", fraudCase);
            model.addAttribute("transactions", riskService.getAssessmentsFor(fraudCase.getCustomerName()));
            return "officer/RiskCaseDetail";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/risk/cases";
        }
    }

    @PostMapping("/risk/cases/{caseId}/decision")
    public String decide(@PathVariable("caseId") String caseId,
                         @RequestParam(value = "decision", defaultValue = "") String decision,
                         @RequestParam(value = "remark", defaultValue = "") String remark,
                         RedirectAttributes redirectAttributes) {
        try {
            FraudCase fraudCase = riskService.resolveCase(caseId, decision, remark);
            redirectAttributes.addFlashAttribute("successMsg", fraudCase.getStatus() == CaseStatus.FROZEN
                    ? fraudCase.getCustomerName() + "'s account is frozen. The decision is saved in the audit trail."
                    : fraudCase.getCustomerName() + "'s account is released and the customer will be notified.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }
        // Only send the officer back to a case page for a case that exists.
        try {
            return "redirect:/risk/cases/" + riskService.getCase(caseId).getCaseId();
        } catch (IllegalArgumentException e) {
            return "redirect:/risk/cases";
        }
    }

    // =====================================================================
    // UC2: Compliance risk reporting and RMiT audit logging
    // =====================================================================

    @GetMapping("/risk/audit-trail")
    public String auditTrail(@RequestParam(value = "reportFrom", required = false)
                             @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate reportFrom,
                             @RequestParam(value = "reportTo", required = false)
                             @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate reportTo,
                             @RequestParam(value = "from", required = false)
                             @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
                             @RequestParam(value = "to", required = false)
                             @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
                             @RequestParam(value = "user", required = false) String user,
                             @RequestParam(value = "category", required = false) String category,
                             Model model) {
        // Compliance report (reporting period defaults to the last 30 days)
        LocalDate periodEnd = reportTo != null ? reportTo : LocalDate.now();
        LocalDate periodStart = reportFrom != null ? reportFrom : periodEnd.minusDays(29);
        model.addAttribute("reportFrom", periodStart);
        model.addAttribute("reportTo", periodEnd);
        try {
            model.addAttribute("report", riskService.buildReport(periodStart, periodEnd));
        } catch (IllegalArgumentException e) {
            model.addAttribute("errorMsg", e.getMessage());
        }

        // Log entries
        model.addAttribute("entries", riskService.searchAudit(from, to, user, category));
        model.addAttribute("categories", riskService.getAuditCategories());
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("user", user);
        model.addAttribute("category", category);
        return "officer/RiskAuditTrail";
    }

    @PostMapping("/risk/audit-trail/export")
    public String export(@RequestParam(value = "format", defaultValue = "") String format,
                         @RequestParam(value = "reportFrom") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate reportFrom,
                         @RequestParam(value = "reportTo") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate reportTo,
                         RedirectAttributes redirectAttributes) {
        try {
            riskService.recordExport(format, reportFrom, reportTo);
            redirectAttributes.addFlashAttribute("successMsg", "The " + format
                    + " export is recorded in the audit trail below. Phase 1 shows the report only; the file download comes in Phase 2.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/risk/audit-trail?reportFrom=" + reportFrom + "&reportTo=" + reportTo;
    }
}
