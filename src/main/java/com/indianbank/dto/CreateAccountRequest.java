package com.indianbank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;

public class CreateAccountRequest {

    @NotBlank(message = "Account holder name cannot be blank")
    private String accountHolderName;

    @NotNull(message = "Opening balance is required")
    @DecimalMin(value = "0.01", message = "Opening balance must be greater than 0")
    private BigDecimal openingBalance;

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public void setAccountHolderName(String accountHolderName) {
        this.accountHolderName = accountHolderName;
    }

    public BigDecimal getOpeningBalance() {
        return openingBalance;
    }

    public void setOpeningBalance(BigDecimal openingBalance) {
        this.openingBalance = openingBalance;
    }
}