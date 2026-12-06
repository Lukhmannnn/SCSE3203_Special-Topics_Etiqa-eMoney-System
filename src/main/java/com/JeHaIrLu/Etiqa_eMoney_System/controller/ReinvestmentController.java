package com.JeHaIrLu.Etiqa_eMoney_System.controller;

import com.JeHaIrLu.Etiqa_eMoney_System.service.ReinvestmentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/reinvestment")
public class ReinvestmentController {

    private final ReinvestmentService reinvestmentService;

    public ReinvestmentController(ReinvestmentService reinvestmentService) {
        this.reinvestmentService = reinvestmentService;
    }

    // View Dashboard & Portfolio History (UC_REINV_03)
    @GetMapping
    public String viewReinvestmentDashboard(Model model) {
        model.addAttribute("availablePayoutBalance", reinvestmentService.getAvailablePayoutBalance());
        model.addAttribute("totalInvested", reinvestmentService.getTotalActivePrincipal());
        model.addAttribute("totalDividends", reinvestmentService.getTotalAccruedDividends());
        model.addAttribute("portfolioList", reinvestmentService.getAllReinvestments());

        return "customer/CustReinvestment";
    }

    // Automated Payout Reinvestment (UC_REINV_01)
    @PostMapping("/create")
    public String createReinvestment(
            @RequestParam("claimRef") String claimRef,
            @RequestParam("fundName") String fundName,
            @RequestParam("amount") double amount,
            @RequestParam(value = "autoCompound", defaultValue = "false") boolean autoCompound,
            RedirectAttributes redirectAttributes) {

        try {
            reinvestmentService.createReinvestment(claimRef, fundName, amount, autoCompound);
            redirectAttributes.addFlashAttribute("successMsg",
                    String.format("Successfully reinvested RM %.2f into %s.", amount, fundName));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }

        return "redirect:/reinvestment";
    }

    // Early Termination / Principal Withdrawal (UC_REINV_02)
    @PostMapping("/withdraw")
    public String withdrawReinvestment(
            @RequestParam("reinvestId") String reinvestId,
            RedirectAttributes redirectAttributes) {

        try {
            double netReturn = reinvestmentService.withdrawReinvestment(reinvestId);
            redirectAttributes.addFlashAttribute("successMsg",
                    String.format("Portfolio %s terminated. RM %.2f credited back to eMoney Wallet (after 1%% early exit fee).",
                            reinvestId, netReturn));
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("errorMsg", e.getMessage());
        }

        return "redirect:/reinvestment";
    }

        // Officer Reinvestment Analysis Dashboard
    @GetMapping("/officer/analysis")
    public String viewOfficerAnalysis(Model model) {
        model.addAttribute("availablePayoutBalance", reinvestmentService.getAvailablePayoutBalance());
        model.addAttribute("totalInvested", reinvestmentService.getTotalActivePrincipal());
        model.addAttribute("totalDividends", reinvestmentService.getTotalAccruedDividends());
        model.addAttribute("totalExitFees", reinvestmentService.getTotalExitFeesCollected());
        model.addAttribute("retentionRate", reinvestmentService.getRetentionRate());
        model.addAttribute("activeCount", reinvestmentService.getActiveCount());
        model.addAttribute("withdrawnCount", reinvestmentService.getWithdrawnCount());
        model.addAttribute("fundBreakdown", reinvestmentService.getActiveCapitalByPolicy());
        model.addAttribute("portfolioList", reinvestmentService.getAllReinvestments());

        return "officer/OfficerReinvestmentAnalysis";
    }

    // UC_REINV_03: Officer Triggers Dividend Batch Processing
    @PostMapping("/officer/run-batch")
    public String runDividendBatch(RedirectAttributes redirectAttributes) {
        int count = reinvestmentService.runBatchDividendCycle();
        redirectAttributes.addFlashAttribute("successMsg",
                "Batch yield cycle completed: accrued dividends credited to " + count + " active policy contract(s).");
        return "redirect:/reinvestment/officer/analysis";
    }                                                               
}
