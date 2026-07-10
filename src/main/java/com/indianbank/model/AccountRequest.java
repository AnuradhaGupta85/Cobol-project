package com.indianbank.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public class AccountRequest {

    @JsonProperty("accountHolderName")
    private String accountHolderName;

    @JsonProperty("openingBalance")
    private Double openingBalance;

    @JsonProperty("choice")
    private Integer choice;

    @JsonProperty("amount")
    private Double amount;

    public AccountRequest() {}

    public AccountRequest(String accountHolderName, Double openingBalance, Integer choice, Double amount) {
        this.accountHolderName = accountHolderName;
        this.openingBalance = openingBalance;
        this.choice = choice;
        this.amount = amount;
    }

    public String getAccountHolderName() {
        return accountHolderName;
    }

    public void setAccountHolderName(String accountHolderName) {
        this.accountHolderName = accountHolderName;
    }

    public Double getOpeningBalance() {
        return openingBalance;
    }

    public void setOpeningBalance(Double openingBalance) {
        this.openingBalance = openingBalance;
    }

    public Integer getChoice() {
        return choice;
    }

    public void setChoice(Integer choice) {
        this.choice = choice;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }
}