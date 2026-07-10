package com.indianbank.model.response;

import java.math.BigDecimal;

/**
 * Generic API response wrapper — carries status message + account state.
 */
public class AccountResponse {

    private String status;       // "SUCCESS" | "FAILED" | "ERROR"
    private String message;
    private String accountHolder;
    private BigDecimal balance;
    private BigDecimal amount;   // echoed back for deposit/withdrawal receipts

    // ---- builder-style static factories ----

    public static AccountResponse success(String message, String accountHolder,
                                          BigDecimal balance, BigDecimal amount) {
        AccountResponse r = new AccountResponse();
        r.status = "SUCCESS";
        r.message = message;
        r.accountHolder = accountHolder;
        r.balance = balance;
        r.amount = amount;
        return r;
    }

    public static AccountResponse success(String message, String accountHolder,
                                          BigDecimal balance) {
        return success(message, accountHolder, balance, null);
    }

    public static AccountResponse failed(String message, String accountHolder,
                                         BigDecimal balance, BigDecimal amount) {
        AccountResponse r = new AccountResponse();
        r.status = "FAILED";
        r.message = message;
        r.accountHolder = accountHolder;
        r.balance = balance;
        r.amount = amount;
        return r;
    }

    public static AccountResponse error(String message) {
        AccountResponse r = new AccountResponse();
        r.status = "ERROR";
        r.message = message;
        return r;
    }

    // ---- getters ----

    public String getStatus() { return status; }
    public String getMessage() { return message; }
    public String getAccountHolder() { return accountHolder; }
    public BigDecimal getBalance() { return balance; }
    public BigDecimal getAmount() { return amount; }
}