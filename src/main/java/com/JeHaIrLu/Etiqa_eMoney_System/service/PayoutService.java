package com.JeHaIrLu.Etiqa_eMoney_System.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.JeHaIrLu.Etiqa_eMoney_System.domain.OfficerPayout;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.PayoutApproved;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.PayoutBank;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.PayoutTransaction;

@Service
public class PayoutService {

    private BigDecimal walletBalance = new BigDecimal("2000.00");
    private final List<PayoutTransaction> transactions = new ArrayList<>();
    private final List<PayoutApproved> approvedClaims = new ArrayList<>();
    private final List<PayoutBank> linkedBanks = new ArrayList<>();
    private final List<OfficerPayout> officerPayouts = new ArrayList<>();
    private final AtomicLong txIdGenerator = new AtomicLong(4);

    public PayoutService() {
        // Customer Transactions
        PayoutTransaction tx1 = new PayoutTransaction(
                1L, "TRA-001", "Payout", "CLM-2026-101 - Motor Windscreen Claim",
                LocalDateTime.now().minusDays(4), new BigDecimal("850.00"), "APPROVED");
        tx1.setUpdatedAt(LocalDateTime.now().minusDays(3));
        tx1.setRemarks("Approved by Claims Officer and credited to eMoney wallet.");
        transactions.add(tx1);

        PayoutTransaction tx2 = new PayoutTransaction(
                2L, "TRA-002", "Withdrawal", "Maybank (**** 4821)",
                LocalDateTime.now().minusDays(2), new BigDecimal("350.00"), "APPROVED");
        tx2.setUpdatedAt(LocalDateTime.now().minusDays(1));
        tx2.setRemarks("DuitNow instant transfer completed.");
        transactions.add(tx2);

        PayoutTransaction tx3 = new PayoutTransaction(
                3L, "TRA-003", "Payout", "CLM-2026-104 - Outpatient Medical Claim",
                LocalDateTime.now().minusHours(5), new BigDecimal("420.00"), "PENDING");
        tx3.setRemarks("Awaiting Claims Officer verification.");
        transactions.add(tx3);

        // Approved Claims Available for Customer Payout Request
        approvedClaims
                .add(new PayoutApproved(1L, "CLM-2026-108", "Motor Accident Repair Claim", new BigDecimal("1500.00")));
        approvedClaims.add(
                new PayoutApproved(2L, "CLM-2026-112", "Dental & Optical Benefit Claim", new BigDecimal("300.00")));

        // Customer Linked Bank Accounts
        linkedBanks.add(new PayoutBank(1L, "Maybank", "**** 4821", "Jeremy Geafri"));
        linkedBanks.add(new PayoutBank(2L, "CIMB Bank", "**** 9034", "Jeremy Geafri"));
        linkedBanks.add(new PayoutBank(3L, "Public Bank", "**** 6712", "Jeremy Geafri"));

        // Claims Officer Queue
        officerPayouts.add(new OfficerPayout(
                1L, "PAY-001", "Sarah Binti Ahmad", "011111-12-2222",
                "CLAIM-001", "Motor Insurance Claim",
                LocalDateTime.now().minusDays(2), new BigDecimal("500.00"), "PENDING"));

        officerPayouts.add(new OfficerPayout(
                2L, "PAY-002", "Daniel Wong", "980514-01-5319",
                "CLAIM-004", "Outpatient Medical Claim",
                LocalDateTime.now().minusDays(1), new BigDecimal("1250.00"), "PENDING"));

        OfficerPayout approvedSample = new OfficerPayout(
                3L, "PAY-003", "Hafiz Zulkifli", "950312-08-6101",
                "CLAIM-002", "Hospitalization Cash Benefit",
                LocalDateTime.now().minusDays(3), new BigDecimal("2000.00"), "APPROVED");
        approvedSample.setApprovedAt(LocalDateTime.now().minusHours(2));
        approvedSample.setOfficerRemarks("Verified against medical discharge summary.");
        officerPayouts.add(approvedSample);
    }

    // ==================== CUSTOMER METHODS ====================

    public BigDecimal getWalletBalance() {
        return walletBalance;
    }

    public List<PayoutApproved> getApprovedClaims() {
        return approvedClaims;
    }

    public List<PayoutBank> getLinkedBanks() {
        return linkedBanks;
    }

    public List<PayoutTransaction> getTransactionsByStatus(String status) {
        return transactions.stream()
                .filter(tx -> status == null || "ALL".equalsIgnoreCase(status)
                        || tx.getStatus().equalsIgnoreCase(status))
                .sorted(Comparator.comparing(PayoutTransaction::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    public PayoutTransaction getTransactionById(Long id) {
        return transactions.stream()
                .filter(tx -> tx.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Transaction record #" + id + " not found."));
    }

    public void createClaimPayout(Long claimId, BigDecimal amount) {
        if (amount == null || amount.compareTo(new BigDecimal("10.00")) < 0) {
            throw new IllegalArgumentException("Minimum payout amount is RM 10.00.");
        }

        PayoutApproved claim = approvedClaims.stream()
                .filter(c -> c.getId().equals(claimId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Selected claim was not found."));

        long nextId = txIdGenerator.getAndIncrement();
        String ref = String.format("TRA-%03d", nextId);
        String detail = claim.getClaimNumber() + " - " + claim.getDescription();

        PayoutTransaction tx = new PayoutTransaction(
                nextId, ref, "Payout", detail, LocalDateTime.now(), amount, "PENDING");
        tx.setRemarks("Submitted by customer; queued for Claims Officer approval.");
        transactions.add(tx);
    }

    public void createWithdrawal(Long bankAccountId, BigDecimal amount) {
        if (amount == null || amount.compareTo(new BigDecimal("10.00")) < 0) {
            throw new IllegalArgumentException("Minimum withdrawal amount is RM 10.00.");
        }
        if (amount.compareTo(walletBalance) > 0) {
            throw new IllegalArgumentException("Withdrawal amount exceeds your available eMoney balance.");
        }

        PayoutBank bank = linkedBanks.stream()
                .filter(b -> b.getId().equals(bankAccountId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Selected bank account was not found."));

        long nextId = txIdGenerator.getAndIncrement();
        String ref = String.format("TRA-%03d", nextId);
        String detail = bank.getBankName() + " (" + bank.getMaskedNumber() + ")";

        walletBalance = walletBalance.subtract(amount);

        PayoutTransaction tx = new PayoutTransaction(
                nextId, ref, "Withdrawal", detail, LocalDateTime.now(), amount, "PENDING");
        tx.setRemarks("Funds reserved; processing bank transfer via DuitNow / IBG.");
        transactions.add(tx);
    }

    public void cancelPendingTransaction(Long id) {
        PayoutTransaction tx = getTransactionById(id);
        if (!"PENDING".equalsIgnoreCase(tx.getStatus())) {
            throw new IllegalArgumentException("Only PENDING requests can be cancelled.");
        }

        tx.setStatus("CANCELLED");
        tx.setUpdatedAt(LocalDateTime.now());
        tx.setRemarks("Cancelled by customer.");

        if ("Withdrawal".equalsIgnoreCase(tx.getType())) {
            walletBalance = walletBalance.add(tx.getAmount());
        }
    }

    // ==================== CLAIMS OFFICER METHODS ====================

    public List<OfficerPayout> searchPayouts(String status, String keyword) {
        String filterStatus = (status == null || status.isBlank()) ? "PENDING" : status.trim().toUpperCase();
        String query = (keyword == null) ? "" : keyword.trim().toLowerCase();

        return officerPayouts.stream()
                .filter(p -> "ALL".equals(filterStatus) || p.getStatus().equalsIgnoreCase(filterStatus))
                .filter(p -> query.isEmpty()
                        || p.getReferenceId().toLowerCase().contains(query)
                        || p.getCustomerName().toLowerCase().contains(query)
                        || p.getClaimNumber().toLowerCase().contains(query))
                .sorted(Comparator.comparing(OfficerPayout::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    public OfficerPayout getPayoutById(Long id) {
        return officerPayouts.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Officer payout record #" + id + " not found."));
    }

    public long getPendingCount() {
        return officerPayouts.stream()
                .filter(p -> "PENDING".equalsIgnoreCase(p.getStatus()))
                .count();
    }

    public BigDecimal getPendingVolume() {
        return officerPayouts.stream()
                .filter(p -> "PENDING".equalsIgnoreCase(p.getStatus()))
                .map(OfficerPayout::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long getApprovedTodayCount() {
        LocalDate today = LocalDate.now();
        return officerPayouts.stream()
                .filter(p -> "APPROVED".equalsIgnoreCase(p.getStatus()))
                .filter(p -> p.getApprovedAt() != null && p.getApprovedAt().toLocalDate().equals(today))
                .count();
    }

    public void approvePayout(Long id, BigDecimal approvedAmount, String remarks) {
        OfficerPayout payout = getPayoutById(id);
        if (!"PENDING".equalsIgnoreCase(payout.getStatus())) {
            throw new IllegalArgumentException("This payout has already been processed.");
        }

        if (approvedAmount != null && approvedAmount.compareTo(BigDecimal.ZERO) > 0) {
            payout.setAmount(approvedAmount);
        }

        payout.setStatus("APPROVED");
        payout.setOfficerRemarks(remarks != null && !remarks.isBlank()
                ? remarks.trim()
                : "Verified and approved by Claims Officer.");
        payout.setApprovedAt(LocalDateTime.now());

        // Sync approval to matching customer transaction & credit eMoney wallet if
        // linked
        transactions.stream()
                .filter(tx -> "PENDING".equalsIgnoreCase(tx.getStatus())
                        && tx.getDetail() != null
                        && tx.getDetail().startsWith(payout.getClaimNumber()))
                .findFirst()
                .ifPresent(tx -> {
                    tx.setAmount(payout.getAmount());
                    tx.setStatus("APPROVED");
                    tx.setUpdatedAt(LocalDateTime.now());
                    tx.setRemarks(payout.getOfficerRemarks());
                    walletBalance = walletBalance.add(payout.getAmount());
                });
    }

    public void rejectPayout(Long id, String reason) {
        OfficerPayout payout = getPayoutById(id);
        if (!"PENDING".equalsIgnoreCase(payout.getStatus())) {
            throw new IllegalArgumentException("This payout has already been processed.");
        }

        String rejectionNote = (reason != null && !reason.isBlank())
                ? reason.trim()
                : "Rejected by Claims Officer.";

        payout.setStatus("REJECTED");
        payout.setOfficerRemarks(rejectionNote);

        // Sync rejection to matching customer transaction if linked
        transactions.stream()
                .filter(tx -> "PENDING".equalsIgnoreCase(tx.getStatus())
                        && tx.getDetail() != null
                        && tx.getDetail().startsWith(payout.getClaimNumber()))
                .findFirst()
                .ifPresent(tx -> {
                    tx.setStatus("REJECTED");
                    tx.setUpdatedAt(LocalDateTime.now());
                    tx.setRemarks(rejectionNote);
                });
    }
}