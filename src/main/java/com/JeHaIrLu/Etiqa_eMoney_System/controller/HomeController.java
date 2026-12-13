package com.JeHaIrLu.Etiqa_eMoney_System.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.JeHaIrLu.Etiqa_eMoney_System.service.ReinvestmentService;

@Controller
public class HomeController {

    private final ReinvestmentService reinvestmentService;

    public HomeController(ReinvestmentService reinvestmentService) {
        this.reinvestmentService = reinvestmentService;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("availablePayoutBalance", reinvestmentService.getAvailablePayoutBalance());
        model.addAttribute("totalInvested", reinvestmentService.getTotalActivePrincipal());
        return "index";
    }

    @GetMapping("/payment/customer")
    public String customerPayment() {
        return "redirect:/customer/payout";
    }

    @GetMapping("/payment/officer")
    public String officerPayment() {
        return "redirect:/officer/payouts";
    }
}