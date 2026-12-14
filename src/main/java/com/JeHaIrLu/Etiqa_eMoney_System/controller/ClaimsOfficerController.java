package com.JeHaIrLu.Etiqa_eMoney_System.controller;

import java.math.BigDecimal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.JeHaIrLu.Etiqa_eMoney_System.domain.Claim;
import com.JeHaIrLu.Etiqa_eMoney_System.domain.ClaimStatus;
import com.JeHaIrLu.Etiqa_eMoney_System.service.ClaimsOfficerPayoutService;
import com.JeHaIrLu.Etiqa_eMoney_System.service.ClaimsService;

@Controller
@RequestMapping("/officer/claims")
public class ClaimsOfficerController {

    private final ClaimsService claimsService;
    private final ClaimsOfficerPayoutService officerPayoutService;

    public ClaimsOfficerController(ClaimsService claimsService,
                                   ClaimsOfficerPayoutService officerPayoutService) {
        this.claimsService = claimsService;
        this.officerPayoutService = officerPayoutService;
    }

    @GetMapping({"", "/analysis"})
    public String viewClaimsAnalysis(
            @RequestParam(defaultValue = "ALL") String status,
            @RequestParam(defaultValue = "ALL") String claimType,
            @RequestParam(required = false) String keyword,
            Model model) {

        // Analytical KPIs
        model.addAttribute("totalClaims", claimsService.getTotalClaimsCount());
        model.addAttribute("submittedCount", claimsService.getCountByStatus(ClaimStatus.SUBMITTED));
        model.addAttribute("underReviewCount", claimsService.getCountByStatus(ClaimStatus.UNDER_REVIEW));
        model.addAttribute("approvedCount", claimsService.getCountByStatus(ClaimStatus.APPROVED));
        model.addAttribute("rejectedCount", claimsService.getCountByStatus(ClaimStatus.REJECTED));

        model.addAttribute("totalClaimedAmount", claimsService.getTotalClaimedAmount());
        model.addAttribute("totalApprovedAmount", claimsService.getTotalApprovedAmount());
        model.addAttribute("averageClaimAmount", claimsService.getAverageClaimAmount());
        model.addAttribute("approvalRate", claimsService.getApprovalRate());

        // Category Breakdown Maps
        model.addAttribute("categoryAmountMap", claimsService.getClaimAmountByCategory());
        model.addAttribute("categoryCountMap", claimsService.getClaimCountByCategory());

        // Filtered Ledger
        model.addAttribute("claimsList", claimsService.searchClaims(status, claimType, keyword));
        model.addAttribute("currentStatus", status.toUpperCase());
        model.addAttribute("currentType", claimType);
        model.addAttribute("keyword", keyword);

        return "officer/OfficerClaimsAnalysis";
    }

    @PostMapping("/{id}/review")
    public String markUnderReview(@PathVariable String id, RedirectAttributes redirectAttributes) {
        Claim updated = claimsService.updateStatus(id, ClaimStatus.UNDER_REVIEW, null, null);
        if (updated != null) {
            redirectAttributes.addFlashAttribute("successMsg",
                    "Claim " + updated.getClaimNumber() + " moved to UNDER REVIEW.");
        }
        return "redirect:/officer/claims/analysis";
    }

    @PostMapping("/{id}/approve")
    public String approveClaim(@PathVariable String id,
                               @RequestParam BigDecimal approvedAmount,
                               RedirectAttributes redirectAttributes) {
        Claim updated = claimsService.updateStatus(id, ClaimStatus.APPROVED, approvedAmount, null);
        if (updated != null) {
            // Forward approved claim to Teammate's Payout Officer queue
            officerPayoutService.createFromClaim(updated);
            redirectAttributes.addFlashAttribute("successMsg",
                    "Claim " + updated.getClaimNumber() + " APPROVED (RM " + approvedAmount + ") and forwarded to Payout Queue.");
        }
        return "redirect:/officer/claims/analysis";
    }

    @PostMapping("/{id}/reject")
    public String rejectClaim(@PathVariable String id,
                              @RequestParam(defaultValue = "Insufficient supporting documentation") String rejectionReason,
                              RedirectAttributes redirectAttributes) {
        Claim updated = claimsService.updateStatus(id, ClaimStatus.REJECTED, null, rejectionReason);
        if (updated != null) {
            redirectAttributes.addFlashAttribute("errorMsg",
                    "Claim " + updated.getClaimNumber() + " REJECTED: " + rejectionReason);
        }
        return "redirect:/officer/claims/analysis";
    }
}