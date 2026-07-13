package com.indianbank.controller;

import com.indianbank.dto.*;
import com.indianbank.service.BankAccountService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing eight endpoints — one per distinct COBOL business operation:
 *
 *   POST /api/accounts                      → Create account  (MAIN-PARA)
 *   GET  /api/accounts                      → List all accounts (LIST-PARA)
 *   POST /api/accounts/{id}/deposit         → Deposit money   (DEPOSIT-PARA)
 *   POST /api/accounts/{id}/withdraw        → Withdraw money  (WITHDRAW-PARA)
 *   GET  /api/accounts/{id}/balance         → Check balance   (BALANCE-PARA)
 *   PUT  /api/accounts/{id}/name            → Edit name       (EDIT-PARA)
 *   POST /api/accounts/{id}/transfer        → Transfer money  (TRANSFER-PARA)
 *   DELETE /api/accounts/{id}               → Delete account  (DELETE-PARA)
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
     * List all accounts in the system.
     *
     * COBOL LIST-PARA (new):
     *   - Iterate through all stored accounts
     *   - Return list with account details
     *
     * GET /api/accounts
     */
    @GetMapping
    public ResponseEntity<ListAccountsResponse> listAllAccounts() {
        ListAccountsResponse response = bankAccountService.listAllAccounts();
        return ResponseEntity.ok(response);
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
     *   - IF WS-BALANCE >= WS-AMOUNT: COMPUTE WS-BALANCE = WS-BALANCE - WS-AMOUNT
     *   - ELSE: TRANSACTION FAILED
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
     * Check balance of an existing account.
     *
     * COBOL BALANCE-PARA:
     *   - Display WS-BALANCE
     *   - Display WS-ACCOUNT-HOLDER
     *
     * GET /api/accounts/{accountId}/balance
     */
    @GetMapping("/{accountId}/balance")
    public ResponseEntity<BalanceResponse> getBalance(
            @PathVariable String accountId) {
        BalanceResponse response = bankAccountService.getBalance(accountId);
        return ResponseEntity.ok(response);
    }

    /**
     * Edit the account holder name.
     *
     * COBOL EDIT-PARA:
     *   - Accept new name
     *   - Update WS-ACCOUNT-HOLDER
     *
     * PUT /api/accounts/{accountId}/name
     * Body: { "accountHolderName": "New Name" }
     */
    @PutMapping("/{accountId}/name")
    public ResponseEntity<EditAccountNameResponse> editAccountName(
            @PathVariable String accountId,
            @Valid @RequestBody EditAccountNameRequest request) {
        EditAccountNameResponse response = bankAccountService.editAccountName(accountId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Transfer money from one account to another.
     *
     * COBOL TRANSFER-PARA:
     *   - Accept sender and recipient account details
     *   - Accept WS-AMOUNT
     *   - IF sender balance >= amount: debit sender, credit recipient
     *   - ELSE: TRANSACTION FAILED
     *
     * POST /api/accounts/{accountId}/transfer
     * Body: { "recipientAccountId": "...", "amount": 2000.00 }
     */
    @PostMapping("/{accountId}/transfer")
    public ResponseEntity<TransferResponse> transfer(
            @PathVariable String accountId,
            @Valid @RequestBody TransferRequest request) {
        TransferResponse response = bankAccountService.transfer(accountId, request);
        return ResponseEntity.ok(response);
    }

    /**
     * Delete an account.
     *
     * COBOL DELETE-PARA:
     *   - Remove account from storage
     *   - Return confirmation
     *
     * DELETE /api/accounts/{accountId}
     */
    @DeleteMapping("/{accountId}")
    public ResponseEntity<DeleteAccountResponse> deleteAccount(
            @PathVariable String accountId) {
        DeleteAccountResponse response = bankAccountService.deleteAccount(accountId);
        return ResponseEntity.ok(response);
    }
}
