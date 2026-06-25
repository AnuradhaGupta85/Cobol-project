package com.indianbank.bankaccount.service;

import com.indianbank.bankaccount.dto.*;
import com.indianbank.bankaccount.exception.AccountNotFoundException;
import com.indianbank.bankaccount.exception.InsufficientFundsException;
import com.indianbank.bankaccount.model.Account;
import com.indianbank.bankaccount.repository.AccountRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Collection;

/**
 * Core business logic migrated from COBOL PROCEDURE DIVISION paragraphs:
 *  - MAIN-PARA     → createAccount()
 *  - DEPOSIT-PARA  → deposit()
 *  - WITHDRAW-PARA → withdraw()
 *  - BALANCE-PARA  → getBalance()
 */
@Service
public class AccountService {

    private final AccountRepository accountRepository;

    public AccountService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    /**
     * MAIN-PARA: Validates name and opening balance, then creates the account.
     * COBOL rules enforced:
     *   - WS-ACCOUNT-HOLDER must not be blank
     *   - WS-BALANCE must not be 0
     */
    public AccountResponse createAccount(CreateAccountRequest request) {
        String holderName = request.getAccountHolder().trim();

        if (holderName.isEmpty()) {
            throw new IllegalArgumentException("Name cannot be blank!");
        }

        if (request.getOpeningBalance().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Opening Balance cannot be 0!");
        }

        Account account = new Account(holderName, request.getOpeningBalance());
        accountRepository.save(account);

        return new AccountResponse(
                account.getAccountId(),
                account.getAccountHolder(),
                account.getBalance(),
                "Hello, " + account.getAccountHolder() + "! Your Account is Ready.",
                "ACTIVE"
        );
    }

    /**
     * DEPOSIT-PARA: Adds the given amount to the account balance.
     * COBOL rule: WS-AMOUNT must not be 0.
     */
    public TransactionResponse deposit(String accountId, TransactionRequest request) {
        Account account = findAccountOrThrow(accountId);

        BigDecimal amount = request.getAmount();

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount cannot be 0 or blank! Please enter a valid amount.");
        }

        // COMPUTE WS-BALANCE = WS-BALANCE + WS-AMOUNT
        account.setBalance(account.getBalance().add(amount));
        accountRepository.save(account);

        return new TransactionResponse(
                account.getAccountId(),
                account.getAccountHolder(),
                amount,
                account.getBalance(),
                "DEPOSIT",
                "DEPOSIT SUCCESSFUL!",
                "SUCCESS"
        );
    }

    /**
     * WITHDRAW-PARA: Deducts the given amount from the account balance.
     * COBOL rules:
     *   - WS-AMOUNT must not be 0
     *   - WS-AMOUNT must not exceed WS-BALANCE (Insufficient Funds)
     */
    public TransactionResponse withdraw(String accountId, TransactionRequest request) {
        Account account = findAccountOrThrow(accountId);

        BigDecimal amount = request.getAmount();

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount cannot be 0 or blank! Please enter a valid amount.");
        }

        // IF WS-AMOUNT > WS-BALANCE → TRANSACTION FAILED
        if (amount.compareTo(account.getBalance()) > 0) {
            throw new InsufficientFundsException(amount, account.getBalance());
        }

        // COMPUTE WS-BALANCE = WS-BALANCE - WS-AMOUNT
        account.setBalance(account.getBalance().subtract(amount));
        accountRepository.save(account);

        return new TransactionResponse(
                account.getAccountId(),
                account.getAccountHolder(),
                amount,
                account.getBalance(),
                "WITHDRAWAL",
                "WITHDRAWAL SUCCESSFUL!",
                "SUCCESS"
        );
    }

    /**
     * BALANCE-PARA: Returns current balance (Account Statement).
     */
    public AccountResponse getBalance(String accountId) {
        Account account = findAccountOrThrow(accountId);

        return new AccountResponse(
                account.getAccountId(),
                account.getAccountHolder(),
                account.getBalance(),
                "ACCOUNT STATEMENT",
                "ACTIVE"
        );
    }

    /**
     * Retrieve all accounts from the in-memory store.
     */
    public Collection<Account> getAllAccounts() {
        return accountRepository.findAll();
    }

    // ── Helper ──────────────────────────────────────────────────────────────

    private Account findAccountOrThrow(String accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException(accountId));
    }
}