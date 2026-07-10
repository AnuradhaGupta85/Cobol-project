package com.indianbank.model.request;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Request body for deposit and withdrawal operations.
 * Maps to COBOL: ACCEPT WS-AMOUNT in DEPOSIT-PARA and WITHDRAW-PARA
 */
public class TransactionRequest {

    @NotNull(message = "Amount is required")
    private BigDecimal amount;

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
}