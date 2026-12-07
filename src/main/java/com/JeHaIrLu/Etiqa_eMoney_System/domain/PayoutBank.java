package com.JeHaIrLu.Etiqa_eMoney_System.domain;

public class PayoutBank {
    private Long id;
    private String bankName;
    private String maskedNumber;

    public PayoutBank(Long id, String bankName, String maskedNumber) {
        this.id = id;
        this.bankName = bankName;
        this.maskedNumber = maskedNumber;
    }

    public Long getId() { return id; }
    public String getBankName() { return bankName; }
    public String getMaskedNumber() { return maskedNumber; }
}