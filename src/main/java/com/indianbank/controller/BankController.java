package com.indianbank.controller;

import com.indianbank.model.request.CreateAccountRequest;
import com.indianbank.model.request.TransactionRequest;
import com.indianbank.model.response.AccountResponse;
import com.indianbank.service.BankService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller — exposes the four distinct business operations from the
 * original COBOL program as clean REST endpoints.
 *
 * COBOL operation → HTTP endpoint mapping:
 *   Account creation (MAIN-PARA)  → POST   /api/accounts
 *   Deposit  (DEPOSIT-PARA)       → POST   /api/accounts/{accountId}/deposit
 *   Withdraw (WITHDRAW-PARA)      → POST   /api/accounts/{accountId}/withdraw
 *   Balance  (BALANCE-PARA)       → GET    /api/accounts/{accountId}/balance
 */
@RestController
@RequestMapping("/api/accounts")
public class BankController {

    private final BankService bankService;

    public BankController(BankService bankService) {
        this.bankService = bankService;
    }

    /**
     * Create a new bank account.
     *
     * COBOL equivalent:
     *   ACCEPT WS-ACCOUNT-HOLDER
     *   ACCEPT WS-BALANCE
     *   + all validation in MAIN-PARA
     */
    @PostMapping
    public ResponseEntity<AccountResponse> createAccount(
            @Valid @RequestBody CreateAccountRequest request) {
        return bankService.createAccount(request);
    }

    /**
     * Deposit money into an account.
     * COBOL equivalent: PERFORM DEPOSIT-PARA
     */
    @PostMapping("/{accountId}/deposit")
    public ResponseEntity<AccountResponse> deposit(
            @PathVariable String accountId,
            @Valid @RequestBody TransactionRequest request) {
        return bankService.deposit(accountId, request);
    }

    /**
     * Withdraw money from an account.
     * COBOL equivalent: PERFORM WITHDRAW-PARA
     */
    @PostMapping("/{accountId}/withdraw")
    public ResponseEntity<AccountResponse> withdraw(
            @PathVariable String accountId,
            @Valid @RequestBody TransactionRequest request) {
        return bankService.withdraw(accountId, request);
    }

    /**
     * Check current balance of an account.
     * COBOL equivalent: PERFORM BALANCE-PARA
     */
    @GetMapping("/{accountId}/balance")
    public ResponseEntity<AccountResponse> checkBalance(
            @PathVariable String accountId) {
        return bankService.checkBalance(accountId);
    }
}