package com.indianbank.bankaccount.model;

import java.math.BigDecimal;
import java.util.UUID;

public class Account {

    private String accountId;
    private String accountHolder;
    private BigDecimal balance;

    public Account() {
        this.accountId = UUID.randomUUID().toString();
        this.balance = BigDecimal.ZERO;
    }

    public Account(String accountHolder, BigDecimal openingBalance) {
        this.accountId = UUID.randomUUID().toString();
        this.accountHolder = accountHolder;
        this.balance = openingBalance;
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
}