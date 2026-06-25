package com.accounting.controller;

import com.accounting.dto.BalanceResponse;
import com.accounting.dto.TransactionRequest;
import com.accounting.dto.TransactionResponse;
import com.accounting.service.AccountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * REST controller exposing the accounting operations as HTTP endpoints.
 *
 * Maps the Node.js CLI menu choices to HTTP routes:
 *   1. View Balance  -> GET  /api/account/balance
 *   2. Credit        -> POST /api/account/credit
 *   3. Debit         -> POST /api/account/debit
 *   4. Exit          -> (application lifecycle, no endpoint needed)
 */
@RestController
@RequestMapping("/api/account")
public class AccountController {

    private final AccountService accountService;

    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    /**
     * GET /api/account/balance
     * Mirrors: handleUserChoice(rl, '1') -> viewBalance()
     */
    @GetMapping("/balance")
    public ResponseEntity<BalanceResponse> getBalance() {
        BigDecimal balance = accountService.getBalance();
        return ResponseEntity.ok(
                new BalanceResponse(balance, "Current balance retrieved successfully")
        );
    }

    /**
     * POST /api/account/credit
     * Mirrors: handleUserChoice(rl, '2') -> creditAccount(amount)
     */
    @PostMapping("/credit")
    public ResponseEntity<TransactionResponse> credit(@RequestBody TransactionRequest request) {
        if (request.getAmount() == null) {
            return ResponseEntity.badRequest().build();
        }
        BigDecimal newBalance = accountService.credit(request.getAmount());
        String message = String.format("Amount credited. New balance: %s", newBalance.stripTrailingZeros().toPlainString());
        return ResponseEntity.ok(new TransactionResponse(newBalance, message));
    }

    /**
     * POST /api/account/debit
     * Mirrors: handleUserChoice(rl, '3') -> debitAccount(amount)
     */
    @PostMapping("/debit")
    public ResponseEntity<TransactionResponse> debit(@RequestBody TransactionRequest request) {
        if (request.getAmount() == null) {
            return ResponseEntity.badRequest().build();
        }
        BigDecimal newBalance = accountService.debit(request.getAmount());
        String message = String.format("Amount debited. New balance: %s", newBalance.stripTrailingZeros().toPlainString());
        return ResponseEntity.ok(new TransactionResponse(newBalance, message));
    }
}