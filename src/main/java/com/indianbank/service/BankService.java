package com.indianbank.service;

import com.indianbank.exception.BankException;
import com.indianbank.model.AccountRequest;
import com.indianbank.model.AccountResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class BankService {

    private static final String SEPARATOR = "====================================";
    private static final String DIVIDER   = "------------------------------------";

    /**
     * Main entry point — mirrors the COBOL program flow:
     *   1. Validate name and opening balance
     *   2. Route to deposit / withdraw / balance-check based on choice
     *   3. Return a structured response that also carries the formatted output
     *      that matches the COBOL terminal output exactly.
     */
    public AccountResponse processTransaction(AccountRequest request) {

        // ── Validate account holder name ──────────────────────────────────────
        if (request.getAccountHolderName() == null
                || request.getAccountHolderName().trim().isEmpty()) {
            throw new BankException(
                    "Name cannot be blank!",
                    HttpStatus.BAD_REQUEST,
                    "INVALID_NAME");
        }

        String name = request.getAccountHolderName().trim();

        // ── Validate opening balance ──────────────────────────────────────────
        if (request.getOpeningBalance() == null || request.getOpeningBalance() <= 0) {
            throw new BankException(
                    "Opening Balance cannot be 0!",
                    HttpStatus.BAD_REQUEST,
                    "INVALID_OPENING_BALANCE");
        }

        double balance = request.getOpeningBalance();

        // ── Validate choice ───────────────────────────────────────────────────
        if (request.getChoice() == null
                || request.getChoice() < 1
                || request.getChoice() > 3) {
            throw new BankException(
                    "Invalid Choice! Please enter 1, 2 or 3 only.",
                    HttpStatus.BAD_REQUEST,
                    "INVALID_CHOICE");
        }

        int choice = request.getChoice();

        // ── Route to the correct operation ────────────────────────────────────
        return switch (choice) {
            case 1 -> processDeposit(name, balance, request.getAmount());
            case 2 -> processWithdraw(name, balance, request.getAmount());
            case 3 -> processBalanceCheck(name, balance);
            default -> throw new BankException(
                    "Invalid Choice! Please enter 1, 2 or 3 only.",
                    HttpStatus.BAD_REQUEST,
                    "INVALID_CHOICE");
        };
    }

    // ── DEPOSIT ───────────────────────────────────────────────────────────────
    private AccountResponse processDeposit(String name, double balance, Double amount) {

        validateTransactionAmount(amount);

        double newBalance = balance + amount;

        String formatted = String.format(
                "Hello, %s!\n%s\n  DEPOSIT SUCCESSFUL!\n%s\n" +
                "  Account Holder : %s\n" +
                "  Amount Deposited: Rs %.2f\n" +
                "  New Balance    : Rs %.2f\n%s",
                name, SEPARATOR, DIVIDER,
                name, amount, newBalance,
                SEPARATOR);

        AccountResponse response = new AccountResponse();
        response.setSuccess(true);
        response.setOperation("DEPOSIT");
        response.setAccountHolderName(name);
        response.setOpeningBalance(balance);
        response.setTransactionAmount(amount);
        response.setNewBalance(newBalance);
        response.setStatus("ACTIVE");
        response.setMessage("Deposit successful");
        response.setFormattedOutput(formatted);
        return response;
    }

    // ── WITHDRAW ──────────────────────────────────────────────────────────────
    private AccountResponse processWithdraw(String name, double balance, Double amount) {

        validateTransactionAmount(amount);

        // Insufficient funds — matches COBOL TRANSACTION FAILED output
        if (amount > balance) {
            String formatted = String.format(
                    "%s\n  [X] TRANSACTION FAILED!\n%s\n" +
                    "  Account Holder  : %s\n" +
                    "  Requested Amount: Rs %.2f\n" +
                    "  Available Bal   : Rs %.2f\n" +
                    "  Reason: Insufficient Funds!\n%s",
                    SEPARATOR, DIVIDER,
                    name, amount, balance,
                    SEPARATOR);

            AccountResponse response = new AccountResponse();
            response.setSuccess(false);
            response.setOperation("WITHDRAW");
            response.setAccountHolderName(name);
            response.setOpeningBalance(balance);
            response.setTransactionAmount(amount);
            response.setNewBalance(balance);
            response.setStatus("FAILED");
            response.setMessage("Insufficient Funds!");
            response.setFormattedOutput(formatted);
            return response;
        }

        double newBalance = balance - amount;

        String formatted = String.format(
                "Hello, %s!\n%s\n  WITHDRAWAL SUCCESSFUL!\n%s\n" +
                "  Account Holder  : %s\n" +
                "  Amount Withdrawn: Rs %.2f\n" +
                "  New Balance     : Rs %.2f\n%s",
                name, SEPARATOR, DIVIDER,
                name, amount, newBalance,
                SEPARATOR);

        AccountResponse response = new AccountResponse();
        response.setSuccess(true);
        response.setOperation("WITHDRAW");
        response.setAccountHolderName(name);
        response.setOpeningBalance(balance);
        response.setTransactionAmount(amount);
        response.setNewBalance(newBalance);
        response.setStatus("ACTIVE");
        response.setMessage("Withdrawal successful");
        response.setFormattedOutput(formatted);
        return response;
    }

    // ── BALANCE CHECK ─────────────────────────────────────────────────────────
    private AccountResponse processBalanceCheck(String name, double balance) {

        String formatted = String.format(
                "Hello, %s!\n%s\n       ACCOUNT STATEMENT\n%s\n" +
                "  Account Holder : %s\n" +
                "  Current Balance: Rs %.2f\n%s\n" +
                "  Status: ACTIVE",
                name, SEPARATOR, DIVIDER,
                name, balance,
                SEPARATOR);

        AccountResponse response = new AccountResponse();
        response.setSuccess(true);
        response.setOperation("BALANCE_CHECK");
        response.setAccountHolderName(name);
        response.setOpeningBalance(balance);
        response.setTransactionAmount(null);
        response.setNewBalance(balance);
        response.setStatus("ACTIVE");
        response.setMessage("Balance check successful");
        response.setFormattedOutput(formatted);
        return response;
    }

    // ── SHARED VALIDATION ─────────────────────────────────────────────────────
    private void validateTransactionAmount(Double amount) {
        if (amount == null || amount <= 0) {
            throw new BankException(
                    "Amount cannot be 0 or blank!",
                    HttpStatus.BAD_REQUEST,
                    "INVALID_AMOUNT");
        }
    }
}