package com.indianbank.dto;

public class DeleteAccountResponse {

    private String accountId;
    private String accountHolder;
    private String status;
    private String message;

    public DeleteAccountResponse() {}

    public DeleteAccountResponse(String accountId, String accountHolder, String status, String message) {
        this.accountId = accountId;
        this.accountHolder = accountHolder;
        this.status = status;
        this.message = message;
    }

    public String getAccountId() {
        return accountId;
    }

    public void setAccountId(String accountId) {
        this.accountId = accountId;
    }

    public String getAccountHolder() {
        return accountHolder;
    }

    public void setAccountHolder(String accountHolder) {
        this.accountHolder = accountHolder;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
