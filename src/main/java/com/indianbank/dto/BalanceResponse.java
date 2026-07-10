package com.indianbank.dto;

import java.math.BigDecimal;

public class BalanceResponse {

    private String accountHolder;
    private BigDecimal currentBalance;
    private String accountStatus;
    private String message;

    public BalanceResponse() {}

    public BalanceResponse(String accountHolder, BigDecimal currentBalance, String accountStatus, String message) {
        this.accountHolder = accountHolder;
        this.currentBalance = currentBalance;
        this.accountStatus = accountStatus;
        this.message = message;
    }

    public String getAccountHolder() {
        return accountHolder;
    }

    public void setAccountHolder(String accountHolder) {
        this.accountHolder = accountHolder;
    }

    public BigDecimal getCurrentBalance() {
        return currentBalance;
    }

    public void setCurrentBalance(BigDecimal currentBalance) {
        this.currentBalance = currentBalance;
    }

    public String getAccountStatus() {
        return accountStatus;
    }

    public void setAccountStatus(String accountStatus) {
        this.accountStatus = accountStatus;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}