package com.JeHaIrLu.Etiqa_eMoney_System.controller;

import com.JeHaIrLu.Etiqa_eMoney_System.service.CustomerPayoutService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;


@Controller
@RequestMapping("/customer/payout")
public class CustomerPayoutController {

    private final CustomerPayoutService payoutService;

    public CustomerPayoutController(CustomerPayoutService payoutService) {
        this.payoutService = payoutService;
    }

    // 1. Main Customer Payout & Withdrawal Page
    // Matches: http://localhost:8080/customer/payout and filter tabs (?status=ALL|PENDING|APPROVED)
    @GetMapping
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

    // 2. Request Claim Payout Page & Form Submission
    // Matches: th:href="@{/customer/payout/request}" and th:action="@{/customer/payout/request}"
    @GetMapping("/request")
    public String showRequestPayoutForm(Model model) {
        model.addAttribute("approvedClaims", payoutService.getApprovedClaims());
        return "customer/CustPaymentRequest";
    }

    @PostMapping("/request")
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

    // 3. Bank Withdrawal Page & Form Submission
    // Matches: th:href="@{/customer/payout/withdraw}" and th:action="@{/customer/payout/withdraw}"
    @GetMapping("/withdraw")
    public String showWithdrawForm(Model model) {
        model.addAttribute("walletBalance", payoutService.getWalletBalance());
        model.addAttribute("linkedBanks", payoutService.getLinkedBanks());
        return "customer/CustWithdraw";
    }

    @PostMapping("/withdraw")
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

    // 4. Track Transaction Details
    // Matches: th:href="@{/customer/payout/{id}(id=${tx.id})}"
    // Numeric regex {id:\d+} prevents non-numeric paths (like /request or /withdraw) from causing 400 errors
    @GetMapping("/{id:\\d+}")
    public String trackTransaction(@PathVariable Long id, Model model, RedirectAttributes redirectAttributes) {
        try {
            model.addAttribute("transaction", payoutService.getTransactionById(id));
            return "customer/CustTrackPayment";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/customer/payout";
        }
    }

    // 5. Cancel Pending Request
    // Matches: th:action="@{/customer/payout/{id}/cancel(id=${tx.id})}"
    @PostMapping("/{id:\\d+}/cancel")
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
}