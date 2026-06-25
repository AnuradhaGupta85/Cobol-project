package com.accounting.exception;

/**
 * Thrown when a debit operation is attempted with an amount
 * greater than the current account balance.
 * Mirrors: 'Insufficient funds for this debit.' in Node.js operations.js
 */
public class InsufficientFundsException extends RuntimeException {

    public InsufficientFundsException(String message) {
        super(message);
    }
}