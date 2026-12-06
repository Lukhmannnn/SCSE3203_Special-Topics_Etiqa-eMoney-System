package com.JeHaIrLu.Etiqa_eMoney_System.controller;

import com.JeHaIrLu.Etiqa_eMoney_System.service.ReinvestmentService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    // 1. Declare the service field
    private final ReinvestmentService reinvestmentService;

    // 2. Constructor injection (Spring supplies ReinvestmentService automatically)
    public HomeController(ReinvestmentService reinvestmentService) {
        this.reinvestmentService = reinvestmentService;
    }

    // 3. Use the injected service in your route
    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("availablePayoutBalance", reinvestmentService.getAvailablePayoutBalance());
        model.addAttribute("totalInvested", reinvestmentService.getTotalActivePrincipal());
        return "index";
    }

    @GetMapping("/payment/customer")
    public String customerPayment() {
        return "customer/CustPayment";
    }

    @GetMapping("/payment/officer")
    public String officerPayment() {
        return "officer/ClaimOfficerPayment";
    }
}