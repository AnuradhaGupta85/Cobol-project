package com.accounting.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

/**
 * Request DTO for credit and debit operations.
 */
public class TransactionRequest {

    @JsonProperty("amount")
    private BigDecimal amount;

    public TransactionRequest() {}

    public TransactionRequest(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}