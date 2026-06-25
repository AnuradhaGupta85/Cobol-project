package com.accounting.data;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.concurrent.atomic.AtomicReference;

/**
 * In-memory data store for account balance.
 * Mirrors the Node.js data.js readBalance/writeBalance module.
 * Thread-safe via AtomicReference.
 */
@Component
public class DataStore {

    private final AtomicReference<BigDecimal> balance =
            new AtomicReference<>(new BigDecimal("1000.00"));

    /**
     * Reads the current balance.
     *
     * @return current balance
     */
    public BigDecimal readBalance() {
        return balance.get();
    }

    /**
     * Writes (overwrites) the balance with the given value.
     *
     * @param newBalance the new balance to store
     */
    public void writeBalance(BigDecimal newBalance) {
        balance.set(newBalance);
    }

    /**
     * Resets balance to the default starting value (1000.00).
     * Useful for testing.
     */
    public void reset() {
        balance.set(new BigDecimal("1000.00"));
    }
}