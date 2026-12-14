package com.JeHaIrLu.Etiqa_eMoney_System.controller;

import java.math.BigDecimal;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.JeHaIrLu.Etiqa_eMoney_System.domain.Claim;
import com.JeHaIrLu.Etiqa_eMoney_System.service.ClaimsService;

@Controller
@RequestMapping("/customer/claims")
public class CustClaimController {

    private final ClaimsService claimsService;

    public CustClaimController(ClaimsService claimsService) {
        this.claimsService = claimsService;
    }

    @GetMapping
    public String viewCustomerClaims(Model model) {
        String currentCustomerId = "CUST001";
        model.addAttribute("claims", claimsService.getClaimsByCustomer(currentCustomerId));
        model.addAttribute("newClaim", new Claim());
        return "customer/CustClaim";
    }

    @PostMapping("/submit")
    public String submitClaim(@ModelAttribute("newClaim") Claim claim, RedirectAttributes redirectAttributes) {
        claim.setCustomerId("CUST001");
        claim.setCustomerName("John Doe");
        Claim savedClaim = claimsService.submitClaim(claim);
        redirectAttributes.addFlashAttribute("successMsg",
                "Claim " + savedClaim.getClaimNumber() + " submitted successfully!");
        return "redirect:/customer/claims";
    }

    @PostMapping("/{id}/update")
    public String updateClaim(@PathVariable String id,
                              @RequestParam String claimType,
                              @RequestParam BigDecimal claimAmount,
                              @RequestParam String description,
                              RedirectAttributes redirectAttributes) {
        boolean updated = claimsService.updateCustomerClaim(id, claimType, claimAmount, description);
        if (updated) {
            redirectAttributes.addFlashAttribute("successMsg", "Claim details updated successfully.");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "Only claims in SUBMITTED status can be edited.");
        }
        return "redirect:/customer/claims";
    }

    @PostMapping("/{id}/delete")
    public String deleteClaim(@PathVariable String id, RedirectAttributes redirectAttributes) {
        boolean deleted = claimsService.deleteClaim(id);
        if (deleted) {
            redirectAttributes.addFlashAttribute("successMsg", "Submitted claim has been withdrawn and deleted.");
        } else {
            redirectAttributes.addFlashAttribute("errorMsg", "Cannot delete a claim that is already under review or processed.");
        }
        return "redirect:/customer/claims";
    }
}