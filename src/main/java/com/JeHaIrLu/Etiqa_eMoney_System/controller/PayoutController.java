package com.JeHaIrLu.Etiqa_eMoney_System.controller;

import java.math.BigDecimal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.JeHaIrLu.Etiqa_eMoney_System.domain.OfficerPayout;
import com.JeHaIrLu.Etiqa_eMoney_System.service.PayoutService;

@Controller
public class PayoutController {

    private final PayoutService payoutService;

    public PayoutController(PayoutService payoutService) {
        this.payoutService = payoutService;
    }

    @GetMapping("/customer/payout")
    public String showCustomerPayoutPage(
            @RequestParam(defaultValue = "ALL") String status,
            Model model) {

        model.addAttribute("walletBalance", payoutService.getWalletBalance());
        model.addAttribute("transactions", payoutService.getTransactionsByStatus(status));
        model.addAttribute("currentStatus", status.toUpperCase());
        model.addAttribute("approvedClaims", payoutService.getApprovedClaims());
        model.addAttribute("linkedBanks", payoutService.getLinkedBanks());

        return "customer/CustPayment";
    }

    @GetMapping("/customer/payout/request")
    public String showRequestPayoutForm(Model model) {
        model.addAttribute("approvedClaims", payoutService.getApprovedClaims());
        return "customer/CustPaymentRequest";
    }

    @PostMapping("/customer/payout/request")
    public String requestClaimPayout(
            @RequestParam Long claimId,
            @RequestParam BigDecimal amount,
            RedirectAttributes redirectAttributes) {
        try {
            payoutService.createClaimPayout(claimId, amount);
            redirectAttributes.addFlashAttribute("successMessage", "Claim payout request submitted.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/customer/payout";
    }

    @GetMapping("/customer/payout/withdraw")
    public String showWithdrawForm(Model model) {
        model.addAttribute("walletBalance", payoutService.getWalletBalance());
        model.addAttribute("linkedBanks", payoutService.getLinkedBanks());
        return "customer/CustPaymentWithdrawal";
    }

    @PostMapping("/customer/payout/withdraw")
    public String withdrawFunds(
            @RequestParam Long bankAccountId,
            @RequestParam BigDecimal amount,
            RedirectAttributes redirectAttributes) {
        try {
            payoutService.createWithdrawal(bankAccountId, amount);
            redirectAttributes.addFlashAttribute("successMessage", "Withdrawal request submitted.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/customer/payout";
    }

    @GetMapping("/customer/payout/{id:\\d+}")
    public String trackTransaction(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("transaction", payoutService.getTransactionById(id));
            return "customer/CustPaymentTrack";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/customer/payout";
        }
    }

    @PostMapping("/customer/payout/{id:\\d+}/cancel")
    public String cancelRequest(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {
        try {
            payoutService.cancelPendingTransaction(id);
            redirectAttributes.addFlashAttribute("successMessage", "Pending request cancelled.");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/customer/payout";
    }

    //This is the claims officer section
    @GetMapping("/officer/payouts")
    public String showOfficerPayoutQueue(
            @RequestParam(defaultValue = "PENDING") String status,
            @RequestParam(required = false) String keyword,
            Model model) {

        model.addAttribute("payouts", payoutService.searchPayouts(status, keyword));
        model.addAttribute("currentStatus", status.toUpperCase());
        model.addAttribute("keyword", keyword);
        model.addAttribute("pendingCount", payoutService.getPendingCount());
        model.addAttribute("pendingVolume", payoutService.getPendingVolume());
        model.addAttribute("approvedTodayCount", payoutService.getApprovedTodayCount());

        return "officer/ClaimOfficerPayment";
    }

    @GetMapping("/officer/payouts/{id:\\d+}/approve")
    public String showApprovePayoutPage(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("payout", payoutService.getPayoutById(id));
            return "officer/ClaimOfficerApprove";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/officer/payouts";
        }
    }

    @PostMapping("/officer/payouts/{id:\\d+}/approve")
    public String approvePayout(
            @PathVariable Long id,
            @RequestParam(required = false) BigDecimal approvedAmount,
            @RequestParam(required = false) String remarks,
            RedirectAttributes redirectAttributes) {

        try {
            OfficerPayout payout = payoutService.getPayoutById(id);
            payoutService.approvePayout(id, approvedAmount, remarks);

            String msg = "Claim " + payout.getClaimNumber() + " (" + payout.getReferenceId() + ") approved and credited to customer eMoney wallet.";
            redirectAttributes.addFlashAttribute("successMessage", msg);
            redirectAttributes.addFlashAttribute("successMsg", msg);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }

        return "redirect:/officer/payouts";
    }

    @PostMapping("/officer/payouts/{id:\\d+}/reject")
    public String rejectPayout(
            @PathVariable Long id,
            @RequestParam(defaultValue = "Policy limit exceeded") String reason,
            RedirectAttributes redirectAttributes) {

        try {
            OfficerPayout payout = payoutService.getPayoutById(id);
            payoutService.rejectPayout(id, reason);

            String msg = "Claim " + payout.getClaimNumber() + " (" + payout.getReferenceId() + ") has been rejected.";
            redirectAttributes.addFlashAttribute("errorMessage", msg);
            redirectAttributes.addFlashAttribute("errorMsg", msg);
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }

        return "redirect:/officer/payouts";
    }
}