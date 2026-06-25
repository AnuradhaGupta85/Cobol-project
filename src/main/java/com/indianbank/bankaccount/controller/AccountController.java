package com.indianbank.bankaccount.controller;

import com.indianbank.bankaccount.dto.*;
import com.indianbank.bankaccount.model.Account;
import com.indianbank.bankaccount.service.AccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collection;

/**
 * REST API layer — exposes every COBOL paragraph as an HTTP endpoint.
 *
 * POST /api/accounts              → MAIN-PARA   (create account)
 * POST /api/accounts/{id}/deposit → DEPOSIT-PARA
 * POST /api/accounts/{id}/withdraw→ WITHDRAW-PARA
 * GET  /api/accounts/{id}/balance → BALANCE-PARA
 * GET  /api/accounts              → list all accounts
 */
@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    /**
     * MAIN-PARA equivalent — create a new bank account.
     */
    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @Valid @RequestBody CreateAccountRequest request) {
        AccountResponse response = accountService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * DEPOSIT-PARA equivalent — deposit money into the account.
     */
    @PostMapping("/{accountId}/deposit")
    public ResponseEntity<TransactionResponse> deposit(
            @PathVariable String accountId,
            @Valid @RequestBody TransactionRequest request) {
        TransactionResponse response = accountService.deposit(accountId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * WITHDRAW-PARA equivalent — withdraw money from the account.
     */
    @PostMapping("/{accountId}/withdraw")
    public ResponseEntity<TransactionResponse> withdraw(
            @PathVariable String accountId,
            @Valid @RequestBody TransactionRequest request) {
        TransactionResponse response = accountService.withdraw(accountId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * BALANCE-PARA equivalent — check current balance (Account Statement).
     */
    @GetMapping("/{accountId}/balance")
    public ResponseEntity<AccountResponse> getBalance(
            @PathVariable String accountId) {
        AccountResponse response = accountService.getBalance(accountId);
        return ResponseEntity.ok(response);
    }

    /**
     * List all accounts in the in-memory store.
     */
    @GetMapping
    public ResponseEntity<Collection<Account>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAllAccounts());
    }
}