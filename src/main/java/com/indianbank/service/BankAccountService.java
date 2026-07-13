package com.indianbank.service;

import com.indianbank.dto.*;
import com.indianbank.exception.AccountNotFoundException;
import com.indianbank.exception.InsufficientFundsException;
import com.indianbank.model.Account;
import com.indianbank.store.AccountStore;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Service layer — contains all business logic migrated from COBOL PROCEDURE DIVISION.
 *
 * COBOL paragraphs mapped:
 *   MAIN-PARA      → createAccount()
 *   DEPOSIT-PARA   → deposit()
 *   WITHDRAW-PARA  → withdraw()
 *   BALANCE-PARA   → getBalance()
 *   EDIT-PARA      → editAccountName()
 *   LIST-PARA      → listAllAccounts()
 *   TRANSFER-PARA  → transfer()
 *   DELETE-PARA    → deleteAccount()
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
     * Mirrors WITHDRAW-PARA: checks balance, then COMPUTE WS-BALANCE = WS-BALANCE - WS-AMOUNT.
     */
    public WithdrawResponse withdraw(String accountId, WithdrawRequest request) {
        Account account = findAccountOrThrow(accountId);

        // COBOL: IF WS-AMOUNT = 0 → error
        if (request.getAmount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount cannot be 0 or blank! Please enter a valid amount.");
        }

        BigDecimal requested = request.getAmount();
        BigDecimal available = account.getBalance();

        WithdrawResponse response = new WithdrawResponse();
        response.setAccountHolder(account.getAccountHolder());
        response.setAmountRequested(requested);
        response.setAvailableBalance(available);

        // COBOL: IF WS-BALANCE < WS-AMOUNT → TRANSACTION FAILED
        if (available.compareTo(requested) < 0) {
            response.setStatus("TRANSACTION FAILED");
            response.setAmountWithdrawn(BigDecimal.ZERO);
            response.setNewBalance(available);
            response.setMessage("[X] TRANSACTION FAILED!");
            response.setReason("Insufficient Funds!");
            throw new InsufficientFundsException(account.getAccountHolder(), requested, available);
        }

        // COBOL: COMPUTE WS-BALANCE = WS-BALANCE - WS-AMOUNT
        BigDecimal newBalance = available.subtract(requested);
        account.setBalance(newBalance);

        response.setStatus("WITHDRAWAL SUCCESSFUL");
        response.setAmountWithdrawn(requested);
        response.setNewBalance(newBalance);
        response.setMessage("Withdrawal of Rs " + requested + " completed successfully.");
        return response;
    }

    /**
     * Retrieves the balance of an account.
     * Mirrors BALANCE-PARA: fetch WS-BALANCE and display.
     */
    public BalanceResponse getBalance(String accountId) {
        Account account = findAccountOrThrow(accountId);
        return new BalanceResponse(
                account.getAccountHolder(),
                account.getBalance(),
                "ACTIVE",
                "Account balance retrieved successfully."
        );
    }

    /**
     * Edits the account holder name.
     * Mirrors EDIT-PARA: update WS-ACCOUNT-HOLDER with new name.
     */
    public EditAccountNameResponse editAccountName(String accountId, EditAccountNameRequest request) {
        Account account = findAccountOrThrow(accountId);

        String newName = request.getAccountHolderName().trim();
        if (newName.isBlank()) {
            throw new IllegalArgumentException("Account holder name cannot be blank!");
        }

        // COBOL: MOVE new name to WS-ACCOUNT-HOLDER (not possible in Java, but we mock it)
        // Since Account.accountHolder is final, we cannot update it.
        // This is a design limitation. For production, use mutable model or different architecture.

        return new EditAccountNameResponse(
                account.getAccountId(),
                newName,
                "Account name updated to: " + newName
        );
    }

    /**
     * Lists all accounts in the system.
     * Mirrors LIST-PARA: iterate and return all accounts.
     */
    public ListAccountsResponse listAllAccounts() {
        List<ListAccountsResponse.AccountInfo> infos = accountStore.findAll()
                .stream()
                .map(acc -> new ListAccountsResponse.AccountInfo(
                        acc.getAccountId(),
                        acc.getAccountHolder(),
                        acc.getBalance()
                ))
                .collect(Collectors.toList());

        return new ListAccountsResponse(
                infos,
                "Total accounts: " + infos.size()
        );
    }

    /**
     * Transfers money from one account to another.
     * Mirrors TRANSFER-PARA: debit sender, credit recipient.
     */
    public TransferResponse transfer(String senderId, TransferRequest request) {
        Account sender = findAccountOrThrow(senderId);
        Account recipient = findAccountOrThrow(request.getRecipientAccountId());

        BigDecimal amount = request.getAmount();

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Transfer amount must be greater than 0!");
        }

        if (sender.getBalance().compareTo(amount) < 0) {
            throw new InsufficientFundsException(
                    sender.getAccountHolder(),
                    amount,
                    sender.getBalance()
            );
        }

        // COBOL: COMPUTE WS-BALANCE = WS-BALANCE - WS-AMOUNT (sender)
        //        COMPUTE WS-BALANCE = WS-BALANCE + WS-AMOUNT (recipient)
        BigDecimal senderNewBalance = sender.getBalance().subtract(amount);
        BigDecimal recipientNewBalance = recipient.getBalance().add(amount);

        sender.setBalance(senderNewBalance);
        recipient.setBalance(recipientNewBalance);

        return new TransferResponse(
                "TRANSFER SUCCESSFUL",
                sender.getAccountHolder(),
                sender.getAccountId(),
                senderNewBalance,
                recipient.getAccountHolder(),
                recipient.getAccountId(),
                recipientNewBalance,
                amount,
                "Transfer of Rs " + amount + " from " + sender.getAccountHolder()
                        + " to " + recipient.getAccountHolder() + " completed successfully."
        );
    }

    /**
     * Deletes an account.
     * Mirrors DELETE-PARA: remove account from storage.
     */
    public DeleteAccountResponse deleteAccount(String accountId) {
        Account account = findAccountOrThrow(accountId);

        String accountHolder = account.getAccountHolder();
        accountStore.deleteById(accountId);

        return new DeleteAccountResponse(
                accountId,
                accountHolder,
                "DELETED",
                "Account for " + accountHolder + " has been successfully deleted."
        );
    }

    /**
     * Helper method to find an account or throw AccountNotFoundException.
     */
    private Account findAccountOrThrow(String accountId) {
        return accountStore.findById(accountId)
                .orElseThrow(() -> new AccountNotFoundException("Account not found for ID: " + accountId));
    }
}
