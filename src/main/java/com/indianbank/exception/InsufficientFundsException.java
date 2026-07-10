package com.indianbank.exception;

import java.math.BigDecimal;

public class InsufficientFundsException extends RuntimeException {

    private final String accountHolder;
    private final BigDecimal requestedAmount;
    private final BigDecimal availableBalance;

    public InsufficientFundsException(String accountHolder, BigDecimal requestedAmount, BigDecimal availableBalance) {
        super("Insufficient Funds!");
        this.accountHolder = accountHolder;
        this.requestedAmount = requestedAmount;
        this.availableBalance = availableBalance;
    }

    public String getAccountHolder() {
        return accountHolder;
    }

    public BigDecimal getRequestedAmount() {
        return requestedAmount;
    }

    public BigDecimal getAvailableBalance() {
        return availableBalance;
    }
}