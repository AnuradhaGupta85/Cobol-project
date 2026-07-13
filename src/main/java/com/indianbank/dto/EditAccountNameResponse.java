package com.indianbank.dto;

public class EditAccountNameResponse {

    private String accountId;
    private String newAccountHolder;
    private String message;

    public EditAccountNameResponse() {}

    public EditAccountNameResponse(String accountId, String newAccountHolder, String message) {
        this.accountId = accountId;
        this.newAccountHolder = newAccountHolder;
        this.message = message;
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public String getNewAccountHolder() {
        return newAccountHolder;
    }

    public void setNewAccountHolder(String newAccountHolder) {
        this.newAccountHolder = newAccountHolder;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
