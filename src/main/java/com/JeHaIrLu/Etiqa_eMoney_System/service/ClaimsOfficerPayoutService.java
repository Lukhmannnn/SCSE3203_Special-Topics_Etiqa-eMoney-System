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

import com.JeHaIrLu.Etiqa_eMoney_System.domain.Claim;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.ClaimStatus;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.OfficerPayout;

@Service
public class ClaimsOfficerPayoutService {

    private final List<OfficerPayout> payouts = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(5);
    private final ClaimsService claimsService;

    public ClaimsOfficerPayoutService(ClaimsService claimsService) {
        this.claimsService = claimsService;

        OfficerPayout p1 = new OfficerPayout(
                1L, "PAY-001", "Sarah Binti Ahmad", "011111-12-2222",
                "CLAIM-001", "Motor Insurance Claim",
                LocalDateTime.now().minusDays(2), new BigDecimal("500.00"), "PENDING");
        p1.setClaimType("Motor");
        payouts.add(p1);

        OfficerPayout p2 = new OfficerPayout(
                2L, "PAY-002", "Daniel Wong", "980514-01-5319",
                "CLAIM-004", "Outpatient Medical Claim",
                LocalDateTime.now().minusDays(1), new BigDecimal("1250.00"), "PENDING");
        p2.setClaimType("Medical");
        payouts.add(p2);

        OfficerPayout p3 = new OfficerPayout(
                3L, "PAY-003", "Nurul Izzah", "000822-10-4412",
                "CLAIM-009", "Windscreen Replacement Claim",
                LocalDateTime.now().minusHours(6), new BigDecimal("850.00"), "PENDING");
        p3.setClaimType("Motor");
        payouts.add(p3);

        OfficerPayout approvedSample = new OfficerPayout(
                4L, "PAY-004", "Hafiz Zulkifli", "950312-08-6101",
                "CLAIM-002", "Hospitalization Cash Benefit",
                LocalDateTime.now().minusDays(3), new BigDecimal("2000.00"), "APPROVED");
        approvedSample.setClaimType("Medical");
        approvedSample.setApprovedAt(LocalDateTime.now().minusHours(2));
        approvedSample.setOfficerRemarks("Verified against medical discharge summary.");
        payouts.add(approvedSample);
    }

    // Automatically push newly submitted customer claims into the Officer Portal queue
    public void createFromClaim(Claim claim) {
        long nextId = idGenerator.getAndIncrement();
        String refId = String.format("PAY-%03d", nextId);

        OfficerPayout payout = new OfficerPayout(
                nextId,
                refId,
                claim.getCustomerName(),
                claim.getCustomerId(),
                claim.getClaimNumber(),
                claim.getDescription(),
                claim.getCreatedAt() != null ? claim.getCreatedAt() : LocalDateTime.now(),
                claim.getClaimAmount(),
                "PENDING"
        );
        payout.setClaimId(claim.getId());
        payout.setClaimType(claim.getClaimType());
        payouts.add(payout);
    }

    public List<OfficerPayout> searchPayouts(String status, String keyword) {
        String filterStatus = (status == null || status.isBlank()) ? "PENDING" : status.trim().toUpperCase();
        String query = (keyword == null) ? "" : keyword.trim().toLowerCase();

        return payouts.stream()
                .filter(p -> "ALL".equals(filterStatus) || p.getStatus().equalsIgnoreCase(filterStatus))
                .filter(p -> query.isEmpty()
                        || p.getReferenceId().toLowerCase().contains(query)
                        || p.getCustomerName().toLowerCase().contains(query)
                        || p.getClaimNumber().toLowerCase().contains(query))
                .sorted(Comparator.comparing(OfficerPayout::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    public OfficerPayout getPayoutById(Long id) {
        return payouts.stream()
                .filter(p -> p.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Payout not found: " + id));
    }

    public long getPendingCount() {
        return payouts.stream()
                .filter(p -> "PENDING".equalsIgnoreCase(p.getStatus()))
                .count();
    }

    public BigDecimal getPendingVolume() {
        return payouts.stream()
                .filter(p -> "PENDING".equalsIgnoreCase(p.getStatus()))
                .map(OfficerPayout::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public long getApprovedTodayCount() {
        LocalDate today = LocalDate.now();
        return payouts.stream()
                .filter(p -> "APPROVED".equalsIgnoreCase(p.getStatus()))
                .filter(p -> p.getApprovedAt() != null && p.getApprovedAt().toLocalDate().equals(today))
                .count();
    }

    public void approvePayout(Long id, BigDecimal approvedAmount, String remarks) {
        OfficerPayout payout = getPayoutById(id);
        if ("PENDING".equalsIgnoreCase(payout.getStatus())) {
            BigDecimal finalAmount = (approvedAmount != null) ? approvedAmount : payout.getAmount();
            payout.setAmount(finalAmount);
            payout.setStatus("APPROVED");
            payout.setOfficerRemarks(remarks);
            payout.setApprovedAt(LocalDateTime.now());

            // Sync status back to customer claim record
            if (payout.getClaimId() != null) {
                claimsService.updateStatus(payout.getClaimId(), ClaimStatus.APPROVED, finalAmount, null);
            }
        }
    }

    public void rejectPayout(Long id, String reason) {
        OfficerPayout payout = getPayoutById(id);
        if ("PENDING".equalsIgnoreCase(payout.getStatus())) {
            String finalReason = (reason == null || reason.isBlank()) ? "Policy limit exceeded" : reason;
            payout.setStatus("REJECTED");
            payout.setOfficerRemarks(finalReason);

            // Sync rejection back to customer claim record
            if (payout.getClaimId() != null) {
                claimsService.updateStatus(payout.getClaimId(), ClaimStatus.REJECTED, null, finalReason);
            }
        }
    }
}