package com.JeHaIrLu.Etiqa_eMoney_System.service;

import com.JeHaIrLu.Etiqa_eMoney_System.domain.Reinvestment;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReinvestmentService {

    private final List<Reinvestment> portfolioList = new ArrayList<>();
    private double availablePayoutBalance = 12500.00;

    public ReinvestmentService() {
        portfolioList.add(new Reinvestment(
                "INV-2026-001", "CLM-88412", "Etiqa Dana Safi (Shariah Equity)",
                5000.00, "5.40% p.a.", 135.00, LocalDate.of(2026, 9, 15), "ACTIVE"
        ));
    }

    public List<Reinvestment> getAllReinvestments() {
        return portfolioList;
    }

    public double getAvailablePayoutBalance() {
        return availablePayoutBalance;
    }

    public double getTotalActivePrincipal() {
        return portfolioList.stream()
                .filter(r -> "ACTIVE".equals(r.getStatus()))
                .mapToDouble(Reinvestment::getPrincipal)
                .sum();
    }

    public double getTotalAccruedDividends() {
        return portfolioList.stream()
                .mapToDouble(Reinvestment::getAccruedDividend)
                .sum();
    }

    public void createReinvestment(String claimRef, String fundName, double amount, boolean autoCompound) {
        if (amount < 100 || amount > availablePayoutBalance) {
            throw new IllegalArgumentException(
                    "Invalid amount. Must be between RM 100.00 and RM " + String.format("%.2f", availablePayoutBalance));
        }

        availablePayoutBalance -= amount;

        String yieldRate = switch (fundName) {
            case "Etiqa Dana Safi (Shariah Equity)" -> "5.40% p.a.";
            case "Etiqa Takafulink Growth Fund" -> "6.15% p.a.";
            default -> "4.25% p.a.";
        };

        String id = String.format("INV-2026-%03d", portfolioList.size() + 1);
        String displayFund = fundName + (autoCompound ? " [Auto-Compound]" : "");

        portfolioList.add(0, new Reinvestment(
                id, claimRef, displayFund, amount, yieldRate, 0.00, LocalDate.now(), "ACTIVE"
        ));
    }

    public double withdrawReinvestment(String reinvestId) {
        for (Reinvestment item : portfolioList) {
            if (item.getReinvestId().equals(reinvestId) && "ACTIVE".equals(item.getStatus())) {
                double netReturn = (item.getPrincipal() * 0.99) + item.getAccruedDividend();
                availablePayoutBalance += netReturn;
                item.setStatus("WITHDRAWN");
                return netReturn;
            }
        }
        throw new IllegalStateException("Active reinvestment record not found: " + reinvestId);
    }
}
