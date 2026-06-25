package com.indianbank.bankaccount.exception;

import java.math.BigDecimal;

public class InsufficientFundsException extends RuntimeException {
    public InsufficientFundsException(BigDecimal requested, BigDecimal available) {
        super("Insufficient funds. Requested: Rs " + requested + ", Available: Rs " + available);
    }
}