package com.JeHaIrLu.Etiqa_eMoney_System.domain;

import java.time.LocalDate;

public class Reinvestment {
    private String reinvestId;
    private String claimRef;
    private String fundName;
    private double principal;
    private String yieldRate;
    private double accruedDividend;
    private LocalDate date;
    private String status;

    public Reinvestment(String reinvestId, String claimRef, String fundName, double principal,
                        String yieldRate, double accruedDividend, LocalDate date, String status) {
        this.reinvestId = reinvestId;
        this.claimRef = claimRef;
        this.fundName = fundName;
        this.principal = principal;
        this.yieldRate = yieldRate;
        this.accruedDividend = accruedDividend;
        this.date = date;
        this.status = status;
    }

    public String getReinvestId() { return reinvestId; }
    public String getClaimRef() { return claimRef; }
    public String getFundName() { return fundName; }
    public double getPrincipal() { return principal; }
    public String getYieldRate() { return yieldRate; }
    public double getAccruedDividend() { return accruedDividend; }
    public void setAccruedDividend(double accruedDividend) { this.accruedDividend = accruedDividend; }
    public LocalDate getDate() { return date; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}