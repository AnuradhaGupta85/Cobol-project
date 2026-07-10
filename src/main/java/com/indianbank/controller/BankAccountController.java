package com.indianbank.controller;

import com.indianbank.dto.*;
import com.indianbank.service.BankAccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing four endpoints — one per distinct COBOL business operation:
 *
 *   POST /api/accounts              → Create account  (MAIN-PARA)
 *   POST /api/accounts/{id}/deposit → Deposit money   (DEPOSIT-PARA)
 *   POST /api/accounts/{id}/withdraw→ Withdraw money  (WITHDRAW-PARA)
 *   GET  /api/accounts/{id}/balance → Check balance   (BALANCE-PARA)
 */
@RestController
@RequestMapping("/api/accounts")
public class BankAccountController {

    private final BankAccountService bankAccountService;

    public BankAccountController(BankAccountService bankAccountService) {
        this.bankAccountService = bankAccountService;
    }

    /**
     * Create a new bank account.
     *
     * COBOL MAIN-PARA:
     *   - Accept WS-ACCOUNT-HOLDER  → accountHolderName
     *   - Accept WS-BALANCE         → openingBalance
     *   - Validation + account setup
     *
     * POST /api/accounts
     * Body: { "accountHolderName": "Rahul Sharma", "openingBalance": 10000.00 }
     */
    @PostMapping
    public ResponseEntity<CreateAccountResponse> createAccount(
            @Valid @RequestBody CreateAccountRequest request) {
        CreateAccountResponse response = bankAccountService.createAccount(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Deposit money into an existing account.
     *
     * COBOL DEPOSIT-PARA:
     *   - Accept WS-AMOUNT
     *   - COMPUTE WS-BALANCE = WS-BALANCE + WS-AMOUNT
     *
     * POST /api/accounts/{accountId}/deposit
     * Body: { "amount": 5000.00 }
     */
    @PostMapping("/{accountId}/deposit")
    public ResponseEntity<DepositResponse> deposit(
            @PathVariable String accountId,
            @Valid @RequestBody DepositRequest request) {
        DepositResponse response = bankAccountService.deposit(accountId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Withdraw money from an existing account.
     *
     * COBOL WITHDRAW-PARA:
     *   - Accept WS-AMOUNT
     *   - Check WS-AMOUNT > WS-BALANCE → Insufficient Funds (422)
     *   - COMPUTE WS-BALANCE = WS-BALANCE - WS-AMOUNT
     *
     * POST /api/accounts/{accountId}/withdraw
     * Body: { "amount": 3000.00 }
     */
    @PostMapping("/{accountId}/withdraw")
    public ResponseEntity<WithdrawResponse> withdraw(
            @PathVariable String accountId,
            @Valid @RequestBody WithdrawRequest request) {
        WithdrawResponse response = bankAccountService.withdraw(accountId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Get the current account balance statement.
     *
     * COBOL BALANCE-PARA:
     *   - Display account holder + current balance + ACTIVE status
     *
     * GET /api/accounts/{accountId}/balance
     */
    @GetMapping("/{accountId}/balance")
    public ResponseEntity<BalanceResponse> getBalance(
            @PathVariable String accountId) {
        BalanceResponse response = bankAccountService.getBalance(accountId);
        return ResponseEntity.ok(response);
    }
}