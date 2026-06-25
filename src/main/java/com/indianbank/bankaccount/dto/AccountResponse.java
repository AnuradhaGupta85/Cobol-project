package com.indianbank.bankaccount.dto;

import java.math.BigDecimal;

public class AccountResponse {

    private String accountId;
    private String accountHolder;
    private BigDecimal balance;
    private String message;
    private String status;

    public AccountResponse() {}

    public AccountResponse(String accountId, String accountHolder, BigDecimal balance, String message, String status) {
        this.accountId = accountId;
        this.accountHolder = accountHolder;
        this.balance = balance;
        this.message = message;
        this.status = status;
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public String getAccountHolder() {
        return accountHolder;
    }

    public void setAccountHolder(String accountHolder) {
        this.accountHolder = accountHolder;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}