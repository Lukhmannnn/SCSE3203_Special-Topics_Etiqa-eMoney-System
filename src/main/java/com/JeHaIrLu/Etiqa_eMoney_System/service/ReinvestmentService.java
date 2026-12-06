package com.JeHaIrLu.Etiqa_eMoney_System.service;

import com.JeHaIrLu.Etiqa_eMoney_System.domain.Reinvestment;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ReinvestmentService {

    private final List<Reinvestment> portfolioList = new ArrayList<>();
    private double availablePayoutBalance = 12500.00;
    private double totalExitFeesCollected = 0.00;

    public ReinvestmentService() {
        portfolioList.add(new Reinvestment(
                "INV-2026-001", "CLM-88412", "Etiqa Dana Safi (Investment-Linked)",
                5000.00, "5.40% p.a.", 135.00, LocalDate.of(2026, 9, 15), "ACTIVE"
        ));
    }

    public List<Reinvestment> getAllReinvestments() {
        return portfolioList;
    }

    public double getAvailablePayoutBalance() {
        return availablePayoutBalance;
    }

    public double getTotalExitFeesCollected() {
        return totalExitFeesCollected;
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

    public double getRetentionRate() {
        double totalPool = availablePayoutBalance + getTotalActivePrincipal();
        return totalPool > 0 ? (getTotalActivePrincipal() / totalPool) * 100.0 : 0.0;
    }

    public long getActiveCount() {
        return portfolioList.stream().filter(r -> "ACTIVE".equals(r.getStatus())).count();
    }

    public long getWithdrawnCount() {
        return portfolioList.stream().filter(r -> "WITHDRAWN".equals(r.getStatus())).count();
    }

    public Map<String, Double> getActiveCapitalByPolicy() {
        Map<String, Double> breakdown = new LinkedHashMap<>();
        for (Reinvestment r : portfolioList) {
            if ("ACTIVE".equals(r.getStatus())) {
                String cleanName = r.getFundName().replace(" [Auto-Compound]", "");
                breakdown.merge(cleanName, r.getPrincipal(), Double::sum);
            }
        }
        return breakdown;
    }

    // UC_REINV_01: Automated Payout Reinvestment
    public void createReinvestment(String claimRef, String fundName, double amount, boolean autoCompound) {
        if (amount < 100 || amount > availablePayoutBalance) {
            throw new IllegalArgumentException(
                    "Invalid amount. Must be between RM 100.00 and RM " + String.format("%.2f", availablePayoutBalance));
        }

        availablePayoutBalance -= amount;

        String yieldRate = switch (fundName) {
            case "Etiqa Dana Safi (Investment-Linked)" -> "5.40% p.a.";
            case "Etiqa e-Protect Family Takaful" -> "4.80% p.a.";
            case "Etiqa e-Medical Pass Takaful" -> "4.25% p.a.";
            case "Etiqa Private Car Takaful Renewal" -> "3.90% p.a.";
            default -> "4.25% p.a.";
        };

        String id = String.format("INV-2026-%03d", portfolioList.size() + 1);
        String displayFund = fundName + (autoCompound ? " [Auto-Compound]" : "");

        portfolioList.add(0, new Reinvestment(
                id, claimRef, displayFund, amount, yieldRate, 0.00, LocalDate.now(), "ACTIVE"
        ));
    }

    // UC_REINV_02: Early Termination / Principal Withdrawal
    public double withdrawReinvestment(String reinvestId) {
        for (Reinvestment item : portfolioList) {
            if (item.getReinvestId().equals(reinvestId) && "ACTIVE".equals(item.getStatus())) {
                double exitFee = item.getPrincipal() * 0.01;
                double netReturn = (item.getPrincipal() - exitFee) + item.getAccruedDividend();

                totalExitFeesCollected += exitFee;
                availablePayoutBalance += netReturn;
                item.setStatus("WITHDRAWN");
                return netReturn;
            }
        }
        throw new IllegalStateException("Active reinvestment record not found: " + reinvestId);
    }

    // UC_REINV_03: Batch Dividend Processing
    public int runBatchDividendCycle() {
        int updated = 0;
        for (Reinvestment r : portfolioList) {
            if ("ACTIVE".equals(r.getStatus())) {
                double monthlyYield = r.getPrincipal() * 0.0045;
                r.setAccruedDividend(r.getAccruedDividend() + monthlyYield);
                updated++;
            }
        }
        return updated;
    }
}