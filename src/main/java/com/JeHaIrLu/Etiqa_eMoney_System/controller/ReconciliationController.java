package com.JeHaIrLu.Etiqa_eMoney_System.controller;

import com.JeHaIrLu.Etiqa_eMoney_System.service.ReconciliationService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;

@Controller
@RequestMapping("/finance/reconciliation")
public class ReconciliationController {

    private final ReconciliationService reconciliationService;

    public ReconciliationController(ReconciliationService reconciliationService) {
        this.reconciliationService = reconciliationService;
    }

    private void populateKpis(Model model) {
        model.addAttribute("pendingTotal", reconciliationService.getPendingTotal());
        model.addAttribute("pendingCount", reconciliationService.getPendingCount());
        model.addAttribute("discrepencyCount", reconciliationService.getDiscrepancyCount());
        model.addAttribute("reconciledTotal", reconciliationService.getReconciledTotal());
        model.addAttribute("reconciledCount", reconciliationService.getReconciledCount());
    }

    @GetMapping
    public String index() {
        return "redirect:/finance/reconciliation/adjust";
    }

    // Use Case 1: Adjust Payout Amount
    @GetMapping("/adjust")
    public String viewAdjustPage(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String selectedClaimId,
            Model model) {
        populateKpis(model);
        model.addAttribute("payoutList", reconciliationService.findPayouts(keyword));
        model.addAttribute("selectedPayout",
                reconciliationService.findPayoutByClaimId(selectedClaimId).orElse(null));
        return "officer/FinanceOfficerAdjust";
    }

    @PostMapping("/adjust")
    public String adjustPayout(
            @RequestParam String claimId,
            @RequestParam BigDecimal adjustedAmount,
            @RequestParam String reasonCode) {
        reconciliationService.adjustPayoutAmount(claimId, adjustedAmount, reasonCode);
        return "redirect:/finance/reconciliation/adjust";
    }

    // Use Case 2: Reconcile Payout Transactions
    @GetMapping("/transactions")
    public String viewReconcilePage(Model model) {
        populateKpis(model);
        model.addAttribute("internalTxList", reconciliationService.getInternalTransactions());
        model.addAttribute("bankTxList", reconciliationService.getBankRecords());
        return "officer/FinanceOfficerReconcile";
    }

    @PostMapping("/upload-statement")
    public String uploadBankStatement(@RequestParam("bankCsv") MultipartFile file) {
        reconciliationService.importBankCsv(file);
        return "redirect:/finance/reconciliation/transactions";
    }

    @PostMapping("/match")
    public String matchTransactions(
            @RequestParam Long internalTxId,
            @RequestParam Long bankTxId,
            @RequestParam String action) {
        reconciliationService.reconcilePair(internalTxId, bankTxId, action);
        return "redirect:/finance/reconciliation/transactions";
    }

    // Use Case 3: Generate Reconciliation Report
    @GetMapping("/report")
    public String viewReportPage(Model model) {
        populateKpis(model);
        return "officer/FinanceOfficerReport";
    }

    @GetMapping("/report/export")
    public ResponseEntity<byte[]> exportReport(
            @RequestParam String startDate,
            @RequestParam String endDate,
            @RequestParam String status,
            @RequestParam String format) {
        String csvContent = reconciliationService.generateCsvReport(status);
        String filename = "reconciliation-report-" + startDate + ".csv";

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.parseMediaType("text/csv"))
                .body(csvContent.getBytes());
    }
}