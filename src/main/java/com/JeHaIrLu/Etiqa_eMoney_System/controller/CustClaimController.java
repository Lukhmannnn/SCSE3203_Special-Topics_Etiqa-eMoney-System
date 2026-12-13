
package com.JeHaIrLu.Etiqa_eMoney_System.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.JeHaIrLu.Etiqa_eMoney_System.domain.Claim;
import com.JeHaIrLu.Etiqa_eMoney_System.service.ClaimsService;

@Controller
@RequestMapping("/customer/claims")
public class CustClaimController {

    @Autowired
    private ClaimsService claimsService;

    @GetMapping
    public String viewCustomerClaims(Model model) {
        String currentCustomerId = "CUST001"; // Default mock customer ID
        model.addAttribute("claims", claimsService.getClaimsByCustomer(currentCustomerId));
        model.addAttribute("newClaim", new Claim());
        return "customer/CustClaim";
    }

    @PostMapping("/submit")
    public String submitClaim(@ModelAttribute("newClaim") Claim claim) {
        claim.setCustomerId("CUST001");
        claim.setCustomerName("John Doe");
        claimsService.submitClaim(claim);
        return "redirect:/customer/claims";
    }
}