package com.indianbank.dto;

import java.math.BigDecimal;

public class TransferResponse {

    private String status;
    private String senderName;
    private String senderAccountId;
    private BigDecimal senderNewBalance;
    private String recipientName;
    private String recipientAccountId;
    private BigDecimal recipientNewBalance;
    private BigDecimal amountTransferred;
    private String message;

    public TransferResponse() {}

    public TransferResponse(String status, String senderName, String senderAccountId,
                            BigDecimal senderNewBalance, String recipientName,
                            String recipientAccountId, BigDecimal recipientNewBalance,
                            BigDecimal amountTransferred, String message) {
        this.status = status;
        this.senderName = senderName;
        this.senderAccountId = senderAccountId;
        this.senderNewBalance = senderNewBalance;
        this.recipientName = recipientName;
        this.recipientAccountId = recipientAccountId;
        this.recipientNewBalance = recipientNewBalance;
        this.amountTransferred = amountTransferred;
        this.message = message;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getSenderName() {
        return senderName;
    }

    public void setSenderName(String senderName) {
        this.senderName = senderName;
    }

    public String getSenderAccountId() {
        return senderAccountId;
    }

    public void setSenderAccountId(String senderAccountId) {
        this.senderAccountId = senderAccountId;
    }

    public BigDecimal getSenderNewBalance() {
        return senderNewBalance;
    }

    public void setSenderNewBalance(BigDecimal senderNewBalance) {
        this.senderNewBalance = senderNewBalance;
    }

    public String getRecipientName() {
        return recipientName;
    }

    public void setRecipientName(String recipientName) {
        this.recipientName = recipientName;
    }

    public String getRecipientAccountId() {
        return recipientAccountId;
    }

    public void setRecipientAccountId(String recipientAccountId) {
        this.recipientAccountId = recipientAccountId;
    }

    public BigDecimal getRecipientNewBalance() {
        return recipientNewBalance;
    }

    public void setRecipientNewBalance(BigDecimal recipientNewBalance) {
        this.recipientNewBalance = recipientNewBalance;
    }

    public BigDecimal getAmountTransferred() {
        return amountTransferred;
    }

    public void setAmountTransferred(BigDecimal amountTransferred) {
        this.amountTransferred = amountTransferred;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}
