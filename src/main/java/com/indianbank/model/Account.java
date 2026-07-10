package com.indianbank.model;

import java.math.BigDecimal;
import java.util.UUID;

public class Account {

    private final String accountId;
    private final String accountHolder;
    private BigDecimal balance;

    public Account(String accountHolder, BigDecimal openingBalance) {
        this.accountId = UUID.randomUUID().toString();
        this.accountHolder = accountHolder;
        this.balance = openingBalance;
    }

    public String getAccountId() {
        return accountId;
    }

    public String getAccountHolder() {
        return accountHolder;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}