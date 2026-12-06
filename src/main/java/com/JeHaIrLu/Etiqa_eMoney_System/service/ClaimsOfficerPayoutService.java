package com.JeHaIrLu.Etiqa_eMoney_System.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.JeHaIrLu.Etiqa_eMoney_System.domain.OfficerPayout;

@Service
public class ClaimsOfficerPayoutService {

    private final List<OfficerPayout> payouts = new ArrayList<>();

    public ClaimsOfficerPayoutService() {
        payouts.add(new OfficerPayout(
                1L, "PAY-001", "Sarah Binti Ahmad", "011111-12-2222",
                "CLAIM-001", "Motor Insurance Claim",
                LocalDateTime.now().minusDays(2), new BigDecimal("500.00"), "PENDING"));

        payouts.add(new OfficerPayout(
                2L, "PAY-002", "Daniel Wong", "980514-01-5319",
                "CLAIM-004", "Outpatient Medical Claim",
                LocalDateTime.now().minusDays(1), new BigDecimal("1250.00"), "PENDING"));

        payouts.add(new OfficerPayout(
                3L, "PAY-003", "Nurul Izzah", "000822-10-4412",
                "CLAIM-009", "Windscreen Replacement Claim",
                LocalDateTime.now().minusHours(6), new BigDecimal("850.00"), "PENDING"));

        OfficerPayout approvedSample = new OfficerPayout(
                4L, "PAY-004", "Hafiz Zulkifli", "950312-08-6101",
                "CLAIM-002", "Hospitalization Cash Benefit",
                LocalDateTime.now().minusDays(3), new BigDecimal("2000.00"), "APPROVED");
        approvedSample.setApprovedAt(LocalDateTime.now().minusHours(2));
        approvedSample.setOfficerRemarks("Verified against medical discharge summary.");
        payouts.add(approvedSample);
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

    public void approvePayout(Long id, String remarks) {
        OfficerPayout payout = getPayoutById(id);
        if ("PENDING".equalsIgnoreCase(payout.getStatus())) {
            payout.setStatus("APPROVED");
            payout.setOfficerRemarks(remarks);
            payout.setApprovedAt(LocalDateTime.now());
        }
    }
}