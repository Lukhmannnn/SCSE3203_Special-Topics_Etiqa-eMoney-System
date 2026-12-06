package com.JeHaIrLu.Etiqa_eMoney_System.service;

import com.JeHaIrLu.Etiqa_eMoney_System.domain.ReconcileBankStatement;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.ReconcileTransaction;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.ReconcileAdjust;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class ReconciliationService {

    private final List<ReconcileAdjust> payouts = new ArrayList<>();
    private final List<ReconcileTransaction> internalTransactions = new ArrayList<>();
    private final List<ReconcileBankStatement> bankRecords = new ArrayList<>();

    public ReconciliationService() {
        // =========================================================
        // 1. Sample Payouts (Use Case 1: Adjust Payout Amount)
        // =========================================================
        payouts.add(new ReconcileAdjust("CLM-001", "POLICY-101", "Sarah Binti Ahmad",
                new BigDecimal("5450.00"), new BigDecimal("5000.00"), "PENDING"));
        payouts.add(new ReconcileAdjust("CLM-002", "POLICY-102", "Daniel Lim Wei Jie",
                new BigDecimal("3200.00"), new BigDecimal("4000.00"), "PENDING"));
        payouts.add(new ReconcileAdjust("CLM-003", "POLICY-103", "Nurul Aina Zulkifli",
                new BigDecimal("1850.00"), new BigDecimal("2500.00"), "PENDING"));
        payouts.add(new ReconcileAdjust("CLM-004", "POLICY-104", "Kavitha Subramaniam",
                new BigDecimal("4500.00"), new BigDecimal("4500.00"), "ADJUSTED"));
        payouts.add(new ReconcileAdjust("CLM-005", "POLICY-105", "Muhammad Hafiz Razak",
                new BigDecimal("6120.00"), new BigDecimal("6000.00"), "PENDING"));

        // =========================================================
        // 2. Sample Internal DB Payouts (Use Case 2: Left Ledger)
        // =========================================================
        internalTransactions.add(new ReconcileTransaction(1L, "TX-2026-001",
                LocalDate.of(2026, 12, 4), new BigDecimal("4500.00"), "MATCHED"));
        internalTransactions.add(new ReconcileTransaction(2L, "TX-2026-002",
                LocalDate.of(2026, 12, 5), new BigDecimal("5000.00"), "UNMATCHED"));
        internalTransactions.add(new ReconcileTransaction(3L, "TX-2026-003",
                LocalDate.of(2026, 12, 5), new BigDecimal("3200.00"), "DISCREPANCY"));
        internalTransactions.add(new ReconcileTransaction(4L, "TX-2026-004",
                LocalDate.of(2026, 12, 6), new BigDecimal("1850.00"), "UNMATCHED"));
        internalTransactions.add(new ReconcileTransaction(5L, "TX-2026-005",
                LocalDate.of(2026, 12, 6), new BigDecimal("2750.00"), "DISCREPANCY"));

        // =========================================================
        // 3. Sample Bank Statement Records (Use Case 2: Right Ledger)
        // =========================================================
        bankRecords.add(new ReconcileBankStatement(101L, "MBB-88901",
                LocalDate.of(2026, 12, 4), new BigDecimal("4500.00"), "MATCHED"));
        bankRecords.add(new ReconcileBankStatement(102L, "MBB-88902",
                LocalDate.of(2026, 12, 5), new BigDecimal("5000.00"), "UNMATCHED"));
        bankRecords.add(new ReconcileBankStatement(103L, "MBB-88903",
                LocalDate.of(2026, 12, 5), new BigDecimal("3150.00"), "DISCREPANCY"));
        bankRecords.add(new ReconcileBankStatement(104L, "MBB-88904",
                LocalDate.of(2026, 12, 6), new BigDecimal("1850.00"), "UNMATCHED"));
        bankRecords.add(new ReconcileBankStatement(105L, "MBB-88905",
                LocalDate.of(2026, 12, 6), new BigDecimal("2700.00"), "DISCREPANCY"));
    }

    // --- KPI Aggregations ---
    public BigDecimal getPendingTotal() {
        return payouts.stream()
                .filter(p -> "PENDING".equals(p.getStatus()))
                .map(ReconcileAdjust::getCalculatedAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long getPendingCount() {
        return payouts.stream().filter(p -> "PENDING".equals(p.getStatus())).count();
    }

    public long getDiscrepancyCount() {
        return internalTransactions.stream()
                .filter(tx -> "DISCREPANCY".equals(tx.getMatchState()))
                .count();
    }

    public BigDecimal getReconciledTotal() {
        return internalTransactions.stream()
                .filter(tx -> "MATCHED".equals(tx.getMatchState()))
                .map(ReconcileTransaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long getReconciledCount() {
        return internalTransactions.stream()
                .filter(tx -> "MATCHED".equals(tx.getMatchState()))
                .count();
    }

    // --- Use Case 1: Adjust Payout Amount ---
    public List<ReconcileAdjust> findPayouts(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return payouts;
        }
        String query = keyword.trim().toLowerCase();
        return payouts.stream()
                .filter(p -> p.getClaimId().toLowerCase().contains(query)
                        || p.getPolicyNo().toLowerCase().contains(query)
                        || p.getBeneficiaryName().toLowerCase().contains(query))
                .collect(Collectors.toList());
    }

    public Optional<ReconcileAdjust> findPayoutByClaimId(String claimId) {
        if (claimId == null || claimId.isBlank()) {
            return Optional.empty();
        }
        return payouts.stream()
                .filter(p -> p.getClaimId().equalsIgnoreCase(claimId.trim()))
                .findFirst();
    }

    public void adjustPayoutAmount(String claimId, BigDecimal adjustedAmount, String reasonCode) {
        findPayoutByClaimId(claimId).ifPresent(payout -> {
            payout.setCalculatedAmount(adjustedAmount);
            payout.setAdjustedAmount(adjustedAmount);
            payout.setAdjustmentReason(reasonCode);
            payout.setStatus("ADJUSTED");
        });
    }

    // --- Use Case 2: Reconcile Payout Transactions ---
    public List<ReconcileTransaction> getInternalTransactions() {
        return internalTransactions;
    }

    public List<ReconcileBankStatement> getBankRecords() {
        return bankRecords;
    }

    public void importBankCsv(MultipartFile file) {
        if (file == null || file.isEmpty()) return;
        try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(file.getInputStream(), StandardCharsets.UTF_8))) {
            String line;
            long nextId = bankRecords.size() + 200L;
            while ((line = reader.readLine()) != null) {
                if (line.startsWith("bankRef") || line.isBlank()) continue;
                String[] cols = line.split(",");
                if (cols.length >= 3) {
                    bankRecords.add(new ReconcileBankStatement(
                            nextId++,
                            cols[0].trim(),
                            LocalDate.parse(cols[1].trim()),
                            new BigDecimal(cols[2].trim()),
                            "UNMATCHED"
                    ));
                }
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to parse bank statement CSV: " + e.getMessage(), e);
        }
    }

    public void reconcilePair(Long internalTxId, Long bankTxId, String action) {
        String newState = "RECONCILE".equalsIgnoreCase(action) ? "MATCHED" : "DISCREPANCY";

        internalTransactions.stream()
                .filter(tx -> tx.getId().equals(internalTxId))
                .findFirst()
                .ifPresent(tx -> tx.setMatchState(newState));

        bankRecords.stream()
                .filter(b -> b.getId().equals(bankTxId))
                .findFirst()
                .ifPresent(b -> b.setMatchState(newState));
    }

    // --- Use Case 3: Generate Reconciliation Report (CSV output) ---
    public String generateCsvReport(String statusFilter) {
        StringBuilder csv = new StringBuilder("RefID,Date,Amount_RM,MatchState\n");
        for (ReconcileTransaction tx : internalTransactions) {
            if ("ALL".equalsIgnoreCase(statusFilter)
                    || ("RECONCILED".equalsIgnoreCase(statusFilter) && "MATCHED".equals(tx.getMatchState()))
                    || ("DISCREPANCY".equalsIgnoreCase(statusFilter) && "DISCREPANCY".equals(tx.getMatchState()))) {
                csv.append(tx.getRefId()).append(",")
                   .append(tx.getDate()).append(",")
                   .append(tx.getAmount()).append(",")
                   .append(tx.getMatchState()).append("\n");
            }
        }
        return csv.toString();
    }
}