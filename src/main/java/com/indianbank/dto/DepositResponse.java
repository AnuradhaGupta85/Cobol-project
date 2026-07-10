package com.indianbank.dto;

import java.math.BigDecimal;

public class DepositResponse {

    private String status;
    private String accountHolder;
    private BigDecimal amountDeposited;
    private BigDecimal newBalance;
    private String message;

    public DepositResponse() {}

    public DepositResponse(String status, String accountHolder, BigDecimal amountDeposited, BigDecimal newBalance, String message) {
        this.status = status;
        this.accountHolder = accountHolder;
        this.amountDeposited = amountDeposited;
        this.newBalance = newBalance;
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAccountHolder() {
        return accountHolder;
    }

    public void setAccountHolder(String accountHolder) {
        this.accountHolder = accountHolder;
    }

    public BigDecimal getAmountDeposited() {
        return amountDeposited;
    }

    public void setAmountDeposited(BigDecimal amountDeposited) {
        this.amountDeposited = amountDeposited;
    }

    public BigDecimal getNewBalance() {
        return newBalance;
    }

    public void setNewBalance(BigDecimal newBalance) {
        this.newBalance = newBalance;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}