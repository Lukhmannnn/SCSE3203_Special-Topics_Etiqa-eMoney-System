package com.JeHaIrLu.Etiqa_eMoney_System.domain;

import java.time.LocalDate;

public class User {
    private final String userId;
    private String fullName;
    private String email;
    private String phone;
    private final String icNumber;
    private String address;
    private UserRole role;
    private UserStatus status;
    private double walletBalance;
    private boolean pendingPayout;
    private final LocalDate registeredOn;

    public User(String userId, String fullName, String icNumber, String email, String phone, String address,
                UserRole role, UserStatus status, double walletBalance, boolean pendingPayout,
                LocalDate registeredOn) {
        this.userId = userId;
        this.fullName = fullName;
        this.icNumber = icNumber;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.role = role;
        this.status = status;
        this.walletBalance = walletBalance;
        this.pendingPayout = pendingPayout;
        this.registeredOn = registeredOn;
    }

    public String getUserId() { return userId; }
    public String getFullName() { return fullName; }
    public String getIcNumber() { return icNumber; }
    public String getEmail() { return email; }
    public String getPhone() { return phone; }
    public String getAddress() { return address; }
    public UserRole getRole() { return role; }
    public UserStatus getStatus() { return status; }
    public double getWalletBalance() { return walletBalance; }
    public boolean isPendingPayout() { return pendingPayout; }
    public LocalDate getRegisteredOn() { return registeredOn; }

    public void setFullName(String fullName) { this.fullName = fullName; }
    public void setEmail(String email) { this.email = email; }
    public void setPhone(String phone) { this.phone = phone; }
    public void setAddress(String address) { this.address = address; }
    public void setRole(UserRole role) { this.role = role; }
    public void setStatus(UserStatus status) { this.status = status; }

    public boolean isActive() { return status == UserStatus.ACTIVE; }
    public boolean isSuspended() { return status == UserStatus.SUSPENDED; }

    /** True when the wallet still holds money or a payout is on its way (blocks account deletion). */
    public boolean hasOutstandingFunds() { return walletBalance > 0 || pendingPayout; }

    /** First letters of the first two names, for the avatar circle. */
    public String getInitials() {
        String[] parts = fullName.trim().split("\\s+");
        String first = parts[0].substring(0, 1);
        String second = parts.length > 1 ? parts[1].substring(0, 1) : "";
        return (first + second).toUpperCase();
    }
}
