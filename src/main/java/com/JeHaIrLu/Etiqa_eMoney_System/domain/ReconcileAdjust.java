package com.JeHaIrLu.Etiqa_eMoney_System.domain;

import java.math.BigDecimal;

public class ReconcileAdjust {
    private String claimId;
    private String policyNo;
    private String beneficiaryName;
    private BigDecimal calculatedAmount;
    private BigDecimal policyCap;
    private BigDecimal adjustedAmount;
    private String status; // PENDING, ADJUSTED, RECONCILED
    private String adjustmentReason;

    public ReconcileAdjust() {}

    public ReconcileAdjust(String claimId, String policyNo, String beneficiaryName,
                  BigDecimal calculatedAmount, BigDecimal policyCap, String status) {
        this.claimId = claimId;
        this.policyNo = policyNo;
        this.beneficiaryName = beneficiaryName;
        this.calculatedAmount = calculatedAmount;
        this.policyCap = policyCap;
        this.status = status;
    }

    public String getClaimId() { return claimId; }
    public void setClaimId(String claimId) { this.claimId = claimId; }

    public String getPolicyNo() { return policyNo; }
    public void setPolicyNo(String policyNo) { this.policyNo = policyNo; }

    public String getBeneficiaryName() { return beneficiaryName; }
    public void setBeneficiaryName(String beneficiaryName) { this.beneficiaryName = beneficiaryName; }

    public BigDecimal getCalculatedAmount() { return calculatedAmount; }
    public void setCalculatedAmount(BigDecimal calculatedAmount) { this.calculatedAmount = calculatedAmount; }

    public BigDecimal getPolicyCap() { return policyCap; }
    public void setPolicyCap(BigDecimal policyCap) { this.policyCap = policyCap; }

    public BigDecimal getAdjustedAmount() { return adjustedAmount; }
    public void setAdjustedAmount(BigDecimal adjustedAmount) { this.adjustedAmount = adjustedAmount; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getAdjustmentReason() { return adjustmentReason; }
    public void setAdjustmentReason(String adjustmentReason) { this.adjustmentReason = adjustmentReason; }
}