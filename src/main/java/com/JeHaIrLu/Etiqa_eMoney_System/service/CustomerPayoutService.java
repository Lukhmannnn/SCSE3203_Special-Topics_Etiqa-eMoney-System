package com.JeHaIrLu.Etiqa_eMoney_System.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.JeHaIrLu.Etiqa_eMoney_System.domain.PayoutApproved;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.PayoutBank;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.PayoutTransaction;

@Service
public class CustomerPayoutService {

    private BigDecimal walletBalance = new BigDecimal("2000.00");
    private final List<PayoutTransaction> transactions = new ArrayList<>();
    private final List<PayoutApproved> approvedClaims = new ArrayList<>();
    private final List<PayoutBank> linkedBanks = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(4);

    public CustomerPayoutService() {
        // Sample transaction history
        transactions.add(new PayoutTransaction(
                1L, "TRA-001", "Payout", "CLM-2026-101 - Motor Windscreen Claim",
                LocalDateTime.now().minusDays(4), new BigDecimal("850.00"), "APPROVED"));
        transactions.add(new PayoutTransaction(
                2L, "TRA-002", "Withdrawal", "Maybank (**** 4821)",
                LocalDateTime.now().minusDays(2), new BigDecimal("350.00"), "APPROVED"));
        transactions.add(new PayoutTransaction(
                3L, "TRA-003", "Payout", "CLM-2026-104 - Outpatient Medical Claim",
                LocalDateTime.now().minusHours(5), new BigDecimal("420.00"), "PENDING"));

        // Sample approved claims for #payoutModal dropdown
        approvedClaims.add(new PayoutApproved(1L, "CLM-2026-108", "Motor Accident Repair Claim", new BigDecimal("1500.00")));
        approvedClaims.add(new PayoutApproved(2L, "CLM-2026-112", "Dental & Optical Benefit Claim", new BigDecimal("300.00")));

        // Sample linked banks for #withdrawalModal dropdown
        linkedBanks.add(new PayoutBank(1L, "Maybank", "**** 4821"));
        linkedBanks.add(new PayoutBank(2L, "CIMB Bank", "**** 9034"));
    }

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
                .filter(tx -> status == null || "ALL".equalsIgnoreCase(status) || tx.getStatus().equalsIgnoreCase(status))
                .sorted(Comparator.comparing(PayoutTransaction::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    public PayoutTransaction getTransactionById(Long id) {
        return transactions.stream()
                .filter(tx -> tx.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Transaction not found: " + id));
    }

    public void createClaimPayout(Long claimId, BigDecimal amount) {
        PayoutApproved claim = approvedClaims.stream()
                .filter(c -> c.getId().equals(claimId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid claim selected"));

        long nextId = idGenerator.getAndIncrement();
        String ref = String.format("TRA-%03d", nextId);
        String detail = claim.getClaimNumber() + " - " + claim.getDescription();

        transactions.add(new PayoutTransaction(
                nextId, ref, "Payout", detail, LocalDateTime.now(), amount, "PENDING"));
    }

    public void createWithdrawal(Long bankAccountId, BigDecimal amount) {
        if (amount.compareTo(walletBalance) > 0) {
            throw new IllegalArgumentException("Insufficient eMoney wallet balance.");
        }

        PayoutBank bank = linkedBanks.stream()
                .filter(b -> b.getId().equals(bankAccountId))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Invalid bank account selected"));

        long nextId = idGenerator.getAndIncrement();
        String ref = String.format("TRA-%03d", nextId);
        String detail = bank.getBankName() + " (" + bank.getMaskedNumber() + ")";

        walletBalance = walletBalance.subtract(amount);
        transactions.add(new PayoutTransaction(
                nextId, ref, "Withdrawal", detail, LocalDateTime.now(), amount, "PENDING"));
    }

    public void cancelPendingTransaction(Long id) {
        PayoutTransaction tx = getTransactionById(id);
        if ("PENDING".equalsIgnoreCase(tx.getStatus())) {
            tx.setStatus("CANCELLED");
            if ("Withdrawal".equalsIgnoreCase(tx.getType())) {
                walletBalance = walletBalance.add(tx.getAmount());
            }
        }
    }
}