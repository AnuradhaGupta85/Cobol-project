package com.accounting.exception;

/**
 * Thrown when a credit or debit operation is attempted with
 * a null or negative amount.
 */
public class InvalidAmountException extends RuntimeException {

    public InvalidAmountException(String message) {
        super(message);
    }
}