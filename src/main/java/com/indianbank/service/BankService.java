package com.indianbank.service;

import com.indianbank.model.Account;
import com.indianbank.model.request.CreateAccountRequest;
import com.indianbank.model.request.TransactionRequest;
import com.indianbank.model.response.AccountResponse;
import com.indianbank.store.AccountStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Optional;

/**
 * Contains all business logic migrated 1-to-1 from the COBOL PROCEDURE DIVISION.
 *
 * COBOL paragraphs → Java methods:
 *   MAIN-PARA        → createAccount()
 *   DEPOSIT-PARA     → deposit()
 *   WITHDRAW-PARA    → withdraw()
 *   BALANCE-PARA     → checkBalance()
 */
@Service
public class BankService {

    private final AccountStore accountStore;

    public BankService(AccountStore accountStore) {
        this.accountStore = accountStore;
    }

    // -----------------------------------------------------------------------
    // COBOL: MAIN-PARA (account creation block)
    // -----------------------------------------------------------------------

    /**
     * Creates a new account with an account holder name and opening balance.
     *
     * COBOL validation rules reproduced exactly:
     *   - Name cannot be blank/spaces           → 400
     *   - Opening balance cannot be 0 or less   → 422
     */
    public ResponseEntity<AccountResponse> createAccount(CreateAccountRequest request) {

        // COBOL: IF WS-ACCOUNT-HOLDER = SPACES
        String name = request.getAccountHolder() == null ? "" : request.getAccountHolder().trim();
        if (name.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.BAD_REQUEST)
                    .body(AccountResponse.error("[!] Name cannot be blank! Exiting... Please try again."));
        }

        // COBOL: IF WS-BALANCE = 0
        BigDecimal opening = request.getOpeningBalance();
        if (opening == null || opening.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity
                    .status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(AccountResponse.error("[!] Opening Balance cannot be 0! Exiting... Please try again."));
        }

        Account account = new Account(name, opening);
        String accountId = accountStore.save(account);

        // Return 201 Created with the new account id so subsequent calls can reference it
        AccountResponse body = AccountResponse.success(
                "Hello, " + name + "! Your Account is Ready.",
                name,
                opening
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .header("X-Account-Id", accountId)
                .body(body);
    }

    // -----------------------------------------------------------------------
    // COBOL: DEPOSIT-PARA
    // -----------------------------------------------------------------------

    /**
     * Deposits money into an existing account.
     *
     * COBOL validation rules:
     *   - Account must exist              → 404
     *   - Amount cannot be 0 or negative  → 422
     */
    public ResponseEntity<AccountResponse> deposit(String accountId, TransactionRequest request) {

        Optional<Account> opt = accountStore.findById(accountId);
        if (opt.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(AccountResponse.error("Account not found. Please create an account first."));
        }

        Account account = opt.get();

        // COBOL: IF WS-AMOUNT = 0
        BigDecimal amount = request.getAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity
                    .status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(AccountResponse.error("[!] Amount cannot be 0 or blank! Please enter a valid amount."));
        }

        // COBOL: COMPUTE WS-BALANCE = WS-BALANCE + WS-AMOUNT
        BigDecimal newBalance = account.getBalance().add(amount);
        account.setBalance(newBalance);
        accountStore.update(accountId, account);

        return ResponseEntity.ok(
                AccountResponse.success(
                        "DEPOSIT SUCCESSFUL!",
                        account.getAccountHolder(),
                        newBalance,
                        amount
                )
        );
    }

    // -----------------------------------------------------------------------
    // COBOL: WITHDRAW-PARA
    // -----------------------------------------------------------------------

    /**
     * Withdraws money from an existing account.
     *
     * COBOL validation rules:
     *   - Account must exist                          → 404
     *   - Amount cannot be 0 or negative              → 422
     *   - Amount cannot exceed available balance       → 409 (Insufficient Funds)
     */
    public ResponseEntity<AccountResponse> withdraw(String accountId, TransactionRequest request) {

        Optional<Account> opt = accountStore.findById(accountId);
        if (opt.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(AccountResponse.error("Account not found. Please create an account first."));
        }

        Account account = opt.get();

        // COBOL: IF WS-AMOUNT = 0
        BigDecimal amount = request.getAmount();
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            return ResponseEntity
                    .status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(AccountResponse.error("[!] Amount cannot be 0 or blank! Please enter a valid amount."));
        }

        // COBOL: ELSE IF WS-AMOUNT > WS-BALANCE  →  Insufficient Funds
        if (amount.compareTo(account.getBalance()) > 0) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .body(AccountResponse.failed(
                            "[X] TRANSACTION FAILED! Reason: Insufficient Funds!",
                            account.getAccountHolder(),
                            account.getBalance(),
                            amount
                    ));
        }

        // COBOL: COMPUTE WS-BALANCE = WS-BALANCE - WS-AMOUNT
        BigDecimal newBalance = account.getBalance().subtract(amount);
        account.setBalance(newBalance);
        accountStore.update(accountId, account);

        return ResponseEntity.ok(
                AccountResponse.success(
                        "WITHDRAWAL SUCCESSFUL!",
                        account.getAccountHolder(),
                        newBalance,
                        amount
                )
        );
    }

    // -----------------------------------------------------------------------
    // COBOL: BALANCE-PARA
    // -----------------------------------------------------------------------

    /**
     * Returns the current balance for an existing account.
     *
     * COBOL: DISPLAY "ACCOUNT STATEMENT" + balance + "Status: ACTIVE"
     */
    public ResponseEntity<AccountResponse> checkBalance(String accountId) {

        Optional<Account> opt = accountStore.findById(accountId);
        if (opt.isEmpty()) {
            return ResponseEntity
                    .status(HttpStatus.NOT_FOUND)
                    .body(AccountResponse.error("Account not found. Please create an account first."));
        }

        Account account = opt.get();

        AccountResponse body = AccountResponse.success(
                "ACCOUNT STATEMENT — Status: ACTIVE",
                account.getAccountHolder(),
                account.getBalance()
        );

        return ResponseEntity.ok(body);
    }
}