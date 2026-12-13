package com.JeHaIrLu.Etiqa_eMoney_System.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.JeHaIrLu.Etiqa_eMoney_System.domain.Claim;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.ClaimStatus;

@Service
public class ClaimsService {

    private final Map<String, Claim> claimsMap = new ConcurrentHashMap<>();

    public List<Claim> getAllClaims() {
        return new ArrayList<>(claimsMap.values());
    }

    public List<Claim> getClaimsByCustomer(String customerId) {
        List<Claim> result = new ArrayList<>();
        for (Claim claim : claimsMap.values()) {
            if (claim.getCustomerId().equals(customerId)) {
                result.add(claim);
            }
        }
        return result;
    }

    public Optional<Claim> getClaimById(String id) {
        return Optional.ofNullable(claimsMap.get(id));
    }

    public Claim submitClaim(Claim claim) {
        String id = UUID.randomUUID().toString();
        claim.setId(id);
        claim.setClaimNumber("CLM-" + (System.currentTimeMillis() % 1000000));
        claim.setStatus(ClaimStatus.SUBMITTED);
        claim.setCreatedAt(LocalDateTime.now());
        claim.setUpdatedAt(LocalDateTime.now());
        claimsMap.put(id, claim);
        return claim;
    }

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
}