package com.indianbank.model.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Request body for POST /api/accounts
 * Maps to COBOL: ACCEPT WS-ACCOUNT-HOLDER + ACCEPT WS-BALANCE
 */
public class CreateAccountRequest {

    @NotBlank(message = "Account holder name cannot be blank")
    private String accountHolder;

    @NotNull(message = "Opening balance is required")
    private BigDecimal openingBalance;

    public String getAccountHolder() {
        return accountHolder;
    }

    public void setAccountHolder(String accountHolder) {
        this.accountHolder = accountHolder;
    }

    public BigDecimal getOpeningBalance() {
        return openingBalance;
    }

    public void setOpeningBalance(BigDecimal openingBalance) {
        this.openingBalance = openingBalance;
    }
}