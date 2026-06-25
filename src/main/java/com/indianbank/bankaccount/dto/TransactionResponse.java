package com.indianbank.bankaccount.dto;

import java.math.BigDecimal;

public class TransactionResponse {

    private String accountId;
    private String accountHolder;
    private BigDecimal amountProcessed;
    private BigDecimal newBalance;
    private String transactionType;
    private String message;
    private String status;

    public TransactionResponse() {}

    public TransactionResponse(String accountId, String accountHolder, BigDecimal amountProcessed,
                                BigDecimal newBalance, String transactionType, String message, String status) {
        this.accountId = accountId;
        this.accountHolder = accountHolder;
        this.amountProcessed = amountProcessed;
        this.newBalance = newBalance;
        this.transactionType = transactionType;
        this.message = message;
        this.status = status;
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

    public BigDecimal getAmountProcessed() {
        return amountProcessed;
    }

    public void setAmountProcessed(BigDecimal amountProcessed) {
        this.amountProcessed = amountProcessed;
    }

    public BigDecimal getNewBalance() {
        return newBalance;
    }

    public void setNewBalance(BigDecimal newBalance) {
        this.newBalance = newBalance;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public void setTransactionType(String transactionType) {
        this.transactionType = transactionType;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}