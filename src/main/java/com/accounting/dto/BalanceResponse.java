package com.accounting.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

/**
 * Response DTO for balance queries.
 */
public class BalanceResponse {

    @JsonProperty("balance")
    private BigDecimal balance;

    @JsonProperty("message")
    private String message;

    public BalanceResponse() {}

    public BalanceResponse(BigDecimal balance, String message) {
        this.balance = balance;
        this.message = message;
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