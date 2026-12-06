package com.JeHaIrLu.Etiqa_eMoney_System.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.JeHaIrLu.Etiqa_eMoney_System.domain.OfficerPayout;
import com.JeHaIrLu.Etiqa_eMoney_System.service.ClaimsOfficerPayoutService;

@Controller
@RequestMapping("/officer/payouts")
public class ClaimsOfficerPayoutController {

    private final ClaimsOfficerPayoutService officerPayoutService;

    public ClaimsOfficerPayoutController(ClaimsOfficerPayoutService officerPayoutService) {
        this.officerPayoutService = officerPayoutService;
    }

    // Use Case 1: View, Filter & Search Claim Payout Queue
    @GetMapping
    public String showOfficerPayoutQueue(
            @RequestParam(defaultValue = "PENDING") String status,
            @RequestParam(required = false) String keyword,
            Model model) {

        model.addAttribute("payouts", officerPayoutService.searchPayouts(status, keyword));
        model.addAttribute("currentStatus", status.toUpperCase());
        model.addAttribute("keyword", keyword);
        model.addAttribute("pendingCount", officerPayoutService.getPendingCount());
        model.addAttribute("pendingVolume", officerPayoutService.getPendingVolume());
        model.addAttribute("approvedTodayCount", officerPayoutService.getApprovedTodayCount());

        return "officer/ClaimOfficerPayment";
    }

    // Use Case 2 (GET): Open Dedicated Review & Approve Page
    @GetMapping("/{id:\\d+}/approve")
    public String showApprovePayoutPage(@PathVariable Long id, Model model) {
        model.addAttribute("payout", officerPayoutService.getPayoutById(id));
        return "officer/ClaimOfficerApprove";
    }

    // Use Case 2 (POST): Confirm Payout Approval
    @PostMapping("/{id:\\d+}/approve")
    public String approvePayout(
            @PathVariable Long id,
            @RequestParam(required = false) String remarks,
            RedirectAttributes redirectAttributes) {

        OfficerPayout payout = officerPayoutService.getPayoutById(id);
        officerPayoutService.approvePayout(id, remarks);

        redirectAttributes.addFlashAttribute(
                "successMessage",
                "Payout " + payout.getReferenceId() + " approved and credited to customer eMoney wallet.");

        return "redirect:/officer/payouts";
    }
}