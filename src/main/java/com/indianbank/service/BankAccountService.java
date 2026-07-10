package com.indianbank.service;

import com.indianbank.dto.*;
import com.indianbank.exception.AccountNotFoundException;
import com.indianbank.exception.InsufficientFundsException;
import com.indianbank.model.Account;
import com.indianbank.store.AccountStore;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Service layer — contains all business logic migrated from COBOL PROCEDURE DIVISION.
 *
 * COBOL paragraphs mapped:
 *   MAIN-PARA      → createAccount()
 *   DEPOSIT-PARA   → deposit()
 *   WITHDRAW-PARA  → withdraw()
 *   BALANCE-PARA   → getBalance()
 */
@Service
public class BankAccountService {

    private final AccountStore accountStore;

    public BankAccountService(AccountStore accountStore) {
        this.accountStore = accountStore;
    }

    /**
     * Creates a new bank account.
     * Mirrors MAIN-PARA validation: name not blank, opening balance > 0.
     */
    public CreateAccountResponse createAccount(CreateAccountRequest request) {
        String holderName = request.getAccountHolderName().trim();

        // COBOL: IF WS-ACCOUNT-HOLDER = SPACES → error
        if (holderName.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank! Please try again.");
        }

        // COBOL: IF WS-BALANCE = 0 → error
        if (request.getOpeningBalance().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Opening Balance cannot be 0! Please try again.");
        }

        Account account = new Account(holderName, request.getOpeningBalance());
        accountStore.save(account);

        return new CreateAccountResponse(
                account.getAccountId(),
                account.getAccountHolder(),
                account.getBalance(),
                "Hello, " + account.getAccountHolder() + "! Your Account is Ready."
        );
    }

    /**
     * Deposits money into an account.
     * Mirrors DEPOSIT-PARA: amount > 0, then COMPUTE WS-BALANCE = WS-BALANCE + WS-AMOUNT.
     */
    public DepositResponse deposit(String accountId, DepositRequest request) {
        Account account = findAccountOrThrow(accountId);

        // COBOL: IF WS-AMOUNT = 0 → error
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount cannot be 0 or blank! Please enter a valid amount.");
        }

        BigDecimal deposited = request.getAmount();
        BigDecimal newBalance = account.getBalance().add(deposited);
        account.setBalance(newBalance);

        DepositResponse response = new DepositResponse();
        response.setStatus("DEPOSIT SUCCESSFUL");
        response.setAccountHolder(account.getAccountHolder());
        response.setAmountDeposited(deposited);
        response.setNewBalance(newBalance);
        response.setMessage("Deposit of Rs " + deposited + " completed successfully.");
        return response;
    }

    /**
     * Withdraws money from an account.
     * Mirrors WITHDRAW-PARA: amount > 0, amount <= balance (else Insufficient Funds),
     * then COMPUTE WS-BALANCE = WS-BALANCE - WS-AMOUNT.
     */
    public WithdrawResponse withdraw(String accountId, WithdrawRequest request) {
        Account account = findAccountOrThrow(accountId);

        // COBOL: IF WS-AMOUNT = 0 → error
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount cannot be 0 or blank! Please enter a valid amount.");
        }

        // COBOL: ELSE IF WS-AMOUNT > WS-BALANCE → TRANSACTION FAILED
        if (request.getAmount().compareTo(account.getBalance()) > 0) {
            throw new InsufficientFundsException(
                    account.getAccountHolder(),
                    request.getAmount(),
                    account.getBalance()
            );
        }

        BigDecimal withdrawn = request.getAmount();
        BigDecimal newBalance = account.getBalance().subtract(withdrawn);
        account.setBalance(newBalance);

        WithdrawResponse response = new WithdrawResponse();
        response.setStatus("WITHDRAWAL SUCCESSFUL");
        response.setAccountHolder(account.getAccountHolder());
        response.setAmountRequested(withdrawn);
        response.setAmountWithdrawn(withdrawn);
        response.setNewBalance(newBalance);
        response.setMessage("Withdrawal of Rs " + withdrawn + " completed successfully.");
        return response;
    }

    /**
     * Returns the current balance statement.
     * Mirrors BALANCE-PARA: display account holder + current balance + ACTIVE status.
     */
    public BalanceResponse getBalance(String accountId) {
        Account account = findAccountOrThrow(accountId);

        return new BalanceResponse(
                account.getAccountHolder(),
                account.getBalance(),
                "ACTIVE",
                "Account Statement for " + account.getAccountHolder()
        );
    }

    // ── Private helpers ─────────────────────────────────────────────────────

    private Account findAccountOrThrow(String accountId) {
        return accountStore.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(
                        "Account not found for ID: " + accountId));
    }
}