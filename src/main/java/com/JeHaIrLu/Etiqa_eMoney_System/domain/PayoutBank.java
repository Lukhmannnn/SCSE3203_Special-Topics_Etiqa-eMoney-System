package com.JeHaIrLu.Etiqa_eMoney_System.domain;

public class PayoutBank {
    private Long id;
    private String bankName;
    private String maskedNumber;
    private String accountHolderName;

    public PayoutBank() {}

    public PayoutBank(Long id, String bankName, String maskedNumber, String accountHolderName) {
        this.id = id;
        this.bankName = bankName;
        this.maskedNumber = maskedNumber;
        this.accountHolderName = accountHolderName;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getBankName() { return bankName; }
    public void setBankName(String bankName) { this.bankName = bankName; }

    public String getMaskedNumber() { return maskedNumber; }
    public void setMaskedNumber(String maskedNumber) { this.maskedNumber = maskedNumber; }

    public String getAccountHolderName() { return accountHolderName; }
    public void setAccountHolderName(String accountHolderName) { this.accountHolderName = accountHolderName; }
}