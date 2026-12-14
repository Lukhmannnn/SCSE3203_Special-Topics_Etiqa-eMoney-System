package com.JeHaIrLu.Etiqa_eMoney_System.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.JeHaIrLu.Etiqa_eMoney_System.domain.Claim;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.ClaimStatus;

@Service
public class ClaimsService {

    private final Map<String, Claim> claimsMap = new ConcurrentHashMap<>();

    public ClaimsService() {
        // Seed realistic claims for demonstration & Claims Analysis metrics
        seedClaim("CLM-100214", "CUST001", "John Doe", "Medical",
                new BigDecimal("480.00"), new BigDecimal("480.00"),
                "Outpatient specialist consultation & lab test", ClaimStatus.APPROVED, null,
                LocalDateTime.now().minusDays(5));

        seedClaim("CLM-100289", "CUST002", "Sarah Binti Ahmad", "Property",
                new BigDecimal("1850.00"), new BigDecimal("1600.00"),
                "Water leakage damage to living room flooring", ClaimStatus.APPROVED, null,
                LocalDateTime.now().minusDays(3));

        seedClaim("CLM-100342", "CUST003", "Daniel Wong", "Travel",
                new BigDecimal("920.00"), null,
                "Flight delay over 12 hours & hotel rebooking", ClaimStatus.UNDER_REVIEW, null,
                LocalDateTime.now().minusDays(2));

        seedClaim("CLM-100398", "CUST004", "Nurul Izzah", "Accident",
                new BigDecimal("3200.00"), null,
                "Sports injury physiotherapy claim (exceeds annual sub-limit)", ClaimStatus.REJECTED,
                "Exceeds outpatient physiotherapy sub-limit", LocalDateTime.now().minusDays(1));

        seedClaim("CLM-100415", "CUST001", "John Doe", "Travel",
                new BigDecimal("350.00"), null,
                "Delayed baggage essentials reimbursement", ClaimStatus.SUBMITTED, null,
                LocalDateTime.now().minusHours(4));
    }

    private void seedClaim(String claimNum, String custId, String custName, String type,
                           BigDecimal amount, BigDecimal approvedAmt, String desc,
                           ClaimStatus status, String rejectReason, LocalDateTime created) {
        String id = UUID.randomUUID().toString();
        Claim c = new Claim();
        c.setId(id);
        c.setClaimNumber(claimNum);
        c.setCustomerId(custId);
        c.setCustomerName(custName);
        c.setClaimType(type);
        c.setClaimAmount(amount);
        c.setApprovedAmount(approvedAmt);
        c.setDescription(desc);
        c.setStatus(status);
        c.setRejectionReason(rejectReason);
        c.setCreatedAt(created);
        c.setUpdatedAt(created);
        claimsMap.put(id, c);
    }

    // --- CRUD OPERATIONS ---

    // READ (All, sorted newest first)
    public List<Claim> getAllClaims() {
        return claimsMap.values().stream()
                .sorted(Comparator.comparing(Claim::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    // READ (By Customer)
    public List<Claim> getClaimsByCustomer(String customerId) {
        return claimsMap.values().stream()
                .filter(c -> c.getCustomerId().equals(customerId))
                .sorted(Comparator.comparing(Claim::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    // READ (Filtered for Officer/Analysis view)
    public List<Claim> searchClaims(String status, String claimType, String keyword) {
        String s = (status == null || status.isBlank()) ? "ALL" : status.trim().toUpperCase();
        String t = (claimType == null || claimType.isBlank()) ? "ALL" : claimType.trim();
        String q = (keyword == null) ? "" : keyword.trim().toLowerCase();

        return claimsMap.values().stream()
                .filter(c -> "ALL".equals(s) || c.getStatus().name().equalsIgnoreCase(s))
                .filter(c -> "ALL".equalsIgnoreCase(t) || c.getClaimType().equalsIgnoreCase(t))
                .filter(c -> q.isEmpty()
                        || c.getClaimNumber().toLowerCase().contains(q)
                        || c.getCustomerName().toLowerCase().contains(q)
                        || (c.getDescription() != null && c.getDescription().toLowerCase().contains(q)))
                .sorted(Comparator.comparing(Claim::getCreatedAt).reversed())
                .collect(Collectors.toList());
    }

    public Optional<Claim> getClaimById(String id) {
        return Optional.ofNullable(claimsMap.get(id));
    }

    // CREATE
    public Claim submitClaim(Claim claim) {
        String id = UUID.randomUUID().toString();
        claim.setId(id);
        claim.setClaimNumber("CLM-" + (100000 + (int) (System.currentTimeMillis() % 900000)));
        claim.setStatus(ClaimStatus.SUBMITTED);
        claim.setCreatedAt(LocalDateTime.now());
        claim.setUpdatedAt(LocalDateTime.now());
        claimsMap.put(id, claim);
        return claim;
    }

    // UPDATE (Customer edits details while SUBMITTED)
    public boolean updateCustomerClaim(String id, String claimType, BigDecimal claimAmount, String description) {
        Claim claim = claimsMap.get(id);
        if (claim != null && claim.getStatus() == ClaimStatus.SUBMITTED) {
            claim.setClaimType(claimType);
            claim.setClaimAmount(claimAmount);
            claim.setDescription(description);
            claim.setUpdatedAt(LocalDateTime.now());
            return true;
        }
        return false;
    }

    // UPDATE (Officer review / status decision)
    public Claim updateStatus(String id, ClaimStatus status, BigDecimal approvedAmount, String rejectionReason) {
        Claim claim = claimsMap.get(id);
        if (claim != null) {
            claim.setStatus(status);
            claim.setUpdatedAt(LocalDateTime.now());
            if (approvedAmount != null) {
                claim.setApprovedAmount(approvedAmount);
            }
            if (rejectionReason != null) {
                claim.setRejectionReason(rejectionReason);
            }
        }
        return claim;
    }

    // DELETE (Customer withdraws/deletes claim if still SUBMITTED)
    public boolean deleteClaim(String id) {
        Claim claim = claimsMap.get(id);
        if (claim != null && claim.getStatus() == ClaimStatus.SUBMITTED) {
            claimsMap.remove(id);
            return true;
        }
        return false;
    }

    // --- CLAIMS ANALYSIS METRICS ---

    public long getTotalClaimsCount() {
        return claimsMap.size();
    }

    public long getCountByStatus(ClaimStatus status) {
        return claimsMap.values().stream()
                .filter(c -> c.getStatus() == status)
                .count();
    }

    public BigDecimal getTotalClaimedAmount() {
        return claimsMap.values().stream()
                .map(c -> c.getClaimAmount() != null ? c.getClaimAmount() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getTotalApprovedAmount() {
        return claimsMap.values().stream()
                .filter(c -> c.getStatus() == ClaimStatus.APPROVED || c.getStatus() == ClaimStatus.DISBURSED)
                .map(c -> c.getApprovedAmount() != null ? c.getApprovedAmount() : c.getClaimAmount())
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getAverageClaimAmount() {
        if (claimsMap.isEmpty()) return BigDecimal.ZERO;
        return getTotalClaimedAmount().divide(BigDecimal.valueOf(claimsMap.size()), 2, RoundingMode.HALF_UP);
    }

    public double getApprovalRate() {
        long decided = getCountByStatus(ClaimStatus.APPROVED)
                + getCountByStatus(ClaimStatus.DISBURSED)
                + getCountByStatus(ClaimStatus.REJECTED);
        if (decided == 0) return 0.0;
        long approved = getCountByStatus(ClaimStatus.APPROVED) + getCountByStatus(ClaimStatus.DISBURSED);
        return (approved * 100.0) / decided;
    }

    // Claim Volume (RM) grouped by Claim Category
    public Map<String, BigDecimal> getClaimAmountByCategory() {
        Map<String, BigDecimal> breakdown = new LinkedHashMap<>();
        for (String cat : List.of("Medical", "Travel", "Accident", "Property")) {
            BigDecimal sum = claimsMap.values().stream()
                    .filter(c -> cat.equalsIgnoreCase(c.getClaimType()))
                    .map(c -> c.getClaimAmount() != null ? c.getClaimAmount() : BigDecimal.ZERO)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            breakdown.put(cat, sum);
        }
        return breakdown;
    }

    // Claim Count grouped by Claim Category
    public Map<String, Long> getClaimCountByCategory() {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (String cat : List.of("Medical", "Travel", "Accident", "Property")) {
            long count = claimsMap.values().stream()
                    .filter(c -> cat.equalsIgnoreCase(c.getClaimType()))
                    .count();
            counts.put(cat, count);
        }
        return counts;
    }
}