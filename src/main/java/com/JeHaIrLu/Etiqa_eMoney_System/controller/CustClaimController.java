package com.JeHaIrLu.Etiqa_eMoney_System.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.JeHaIrLu.Etiqa_eMoney_System.domain.Claim;
import com.JeHaIrLu.Etiqa_eMoney_System.service.ClaimsOfficerPayoutService;
import com.JeHaIrLu.Etiqa_eMoney_System.service.ClaimsService;

@Controller
@RequestMapping("/customer/claims")
public class CustClaimController {

    private final ClaimsService claimsService;
    private final ClaimsOfficerPayoutService officerPayoutService;

    public CustClaimController(ClaimsService claimsService, ClaimsOfficerPayoutService officerPayoutService) {
        this.claimsService = claimsService;
        this.officerPayoutService = officerPayoutService;
    }

    @GetMapping
    public String viewCustomerClaims(Model model) {
        String currentCustomerId = "CUST001";
        model.addAttribute("claims", claimsService.getClaimsByCustomer(currentCustomerId));
        model.addAttribute("newClaim", new Claim());
        return "customer/CustClaim";
    }

    @PostMapping("/submit")
    public String submitClaim(@ModelAttribute("newClaim") Claim claim) {
        claim.setCustomerId("CUST001");
        claim.setCustomerName("John Doe");
        Claim savedClaim = claimsService.submitClaim(claim);

        // Send submitted claim to Claim Officer Portal queue
        officerPayoutService.createFromClaim(savedClaim);

        return "redirect:/customer/claims";
    }
}