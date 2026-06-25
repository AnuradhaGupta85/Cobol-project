package com.accounting.service;

import com.accounting.data.DataStore;
import com.accounting.exception.InsufficientFundsException;
import com.accounting.exception.InvalidAmountException;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Service layer for account operations.
 * Mirrors the Node.js operations.js: viewBalance, creditAccount, debitAccount.
 */
@Service
public class AccountService {

    private final DataStore dataStore;

    public AccountService(DataStore dataStore) {
        this.dataStore = dataStore;
    }

    /**
     * Returns the current account balance.
     * Mirrors: viewBalance() -> readBalance()
     *
     * @return current balance
     */
    public BigDecimal getBalance() {
        return dataStore.readBalance();
    }

    /**
     * Credits (adds) the given amount to the account balance.
     * Mirrors: creditAccount(amount) -> writeBalance(balance + amount)
     * Accepts zero amount (balance unchanged).
     *
     * @param amount amount to credit (must be >= 0)
     * @return new balance after credit
     * @throws InvalidAmountException if amount is null or negative
     */
    public BigDecimal credit(BigDecimal amount) {
        validateAmount(amount);

        BigDecimal current = dataStore.readBalance();
        BigDecimal newBalance = current.add(amount).setScale(2, RoundingMode.HALF_UP);
        dataStore.writeBalance(newBalance);
        return newBalance;
    }

    /**
     * Debits (subtracts) the given amount from the account balance.
     * Mirrors: debitAccount(amount) -> writeBalance(balance - amount)
     * Accepts zero amount (balance unchanged).
     *
     * @param amount amount to debit (must be >= 0)
     * @return new balance after debit
     * @throws InvalidAmountException    if amount is null or negative
     * @throws InsufficientFundsException if amount exceeds current balance
     */
    public BigDecimal debit(BigDecimal amount) {
        validateAmount(amount);

        BigDecimal current = dataStore.readBalance();
        if (amount.compareTo(current) > 0) {
            throw new InsufficientFundsException("Insufficient funds for this debit.");
        }

        BigDecimal newBalance = current.subtract(amount).setScale(2, RoundingMode.HALF_UP);
        dataStore.writeBalance(newBalance);
        return newBalance;
    }

    // ─── Private Helpers ──────────────────────────────────────────────────────

    private void validateAmount(BigDecimal amount) {
        if (amount == null) {
            throw new InvalidAmountException("Amount must be non-negative and cannot be null.");
        }
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new InvalidAmountException("Amount must be non-negative.");
        }
    }
}