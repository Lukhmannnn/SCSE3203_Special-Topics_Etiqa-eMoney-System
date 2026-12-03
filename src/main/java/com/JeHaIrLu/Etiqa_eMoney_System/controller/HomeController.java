package com.JeHaIrLu.Etiqa_eMoney_System.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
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