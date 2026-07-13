package com.indianbank.dto;

import jakarta.validation.constraints.NotBlank;

public class EditAccountNameRequest {

    @NotBlank(message = "Account holder name cannot be blank")
    private String accountHolderName;

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public void setAccountHolderName(String accountHolderName) {
        this.accountHolderName = accountHolderName;
    }
}
