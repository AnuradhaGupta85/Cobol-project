package com.indianbank.model;

import java.math.BigDecimal;

/**
 * Represents a bank account — mirrors COBOL WS-ACCOUNT-HOLDER and WS-BALANCE.
 * Kept in-memory (no DB) to match the original COBOL single-session design.
 */
public class Account {

    private String accountHolder;
    private BigDecimal balance;

    public Account() {}

    public Account(String accountHolder, BigDecimal balance) {
        this.accountHolder = accountHolder;
        this.balance = balance;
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