package com.JeHaIrLu.Etiqa_eMoney_System.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/officer/claims")
public class ClaimsOfficerController {

    @GetMapping
    public String redirectToUnifiedPortal() {
        return "redirect:/officer/payouts";
    }
}