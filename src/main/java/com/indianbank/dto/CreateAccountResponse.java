package com.indianbank.dto;

import java.math.BigDecimal;

public class CreateAccountResponse {

    private String accountId;
    private String accountHolder;
    private BigDecimal balance;
    private String message;

    public CreateAccountResponse() {}

    public CreateAccountResponse(String accountId, String accountHolder, BigDecimal balance, String message) {
        this.accountId = accountId;
        this.accountHolder = accountHolder;
        this.balance = balance;
        this.message = message;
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
}