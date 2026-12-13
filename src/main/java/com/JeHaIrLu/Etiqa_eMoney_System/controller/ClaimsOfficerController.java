package com.JeHaIrLu.Etiqa_eMoney_System.controller;

import java.math.BigDecimal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.JeHaIrLu.Etiqa_eMoney_System.domain.ClaimStatus;
import com.JeHaIrLu.Etiqa_eMoney_System.service.ClaimsService;

@Controller
@RequestMapping("/officer/claims")
public class ClaimsOfficerController {

    @Autowired
    private ClaimsService claimsService;

    @GetMapping
    public String listAllClaims(Model model) {
        model.addAttribute("claims", claimsService.getAllClaims());
        return "officer/ClaimOfficerApprove";
    }

    @PostMapping("/{id}/approve")
    public String approveClaim(@PathVariable("id") String id, @RequestParam("approvedAmount") BigDecimal approvedAmount) {
        claimsService.updateStatus(id, ClaimStatus.APPROVED, approvedAmount, null);
        return "redirect:/officer/claims";
    }

    @PostMapping("/{id}/reject")
    public String rejectClaim(@PathVariable("id") String id, @RequestParam("reason") String reason) {
        claimsService.updateStatus(id, ClaimStatus.REJECTED, null, reason);
        return "redirect:/officer/claims";
    }
}