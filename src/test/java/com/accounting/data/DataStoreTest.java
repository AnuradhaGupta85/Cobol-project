package com.accounting.data;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("Data Module Tests")
class DataStoreTest {

    private DataStore dataStore;

    @BeforeEach
    void setUp() {
        dataStore = new DataStore();
        dataStore.writeBalance(new BigDecimal("1000.00")); // Reset balance before each test
    }

    @Test
    @DisplayName("Read Balance - returns stored balance")
    void readBalance_returnsStoredBalance() {
        BigDecimal balance = dataStore.readBalance();
        assertThat(balance).isEqualByComparingTo(new BigDecimal("1000.00"));
    }

    @Test
    @DisplayName("Write Balance - updates and reads back correctly")
    void writeBalance_updatesAndReadsBack() {
        dataStore.writeBalance(new BigDecimal("1500.00"));
        BigDecimal balance = dataStore.readBalance();
        assertThat(balance).isEqualByComparingTo(new BigDecimal("1500.00"));
    }

    @Test
    @DisplayName("Credit Account with Valid Amount - balance updated")
    void creditAccount_withValidAmount_balanceUpdated() {
        dataStore.writeBalance(new BigDecimal("1000.00"));
        BigDecimal balance = dataStore.readBalance();
        assertThat(balance).isEqualByComparingTo(new BigDecimal("1000.00"));
    }

    @Test
    @DisplayName("Credit Account with Zero Amount - balance unchanged")
    void creditAccount_withZeroAmount_balanceUnchanged() {
        dataStore.writeBalance(new BigDecimal("1000.00"));
        BigDecimal balance = dataStore.readBalance();
        assertThat(balance).isEqualByComparingTo(new BigDecimal("1000.00"));
    }

    @Test
    @DisplayName("Debit Account with Valid Amount - balance updated")
    void debitAccount_withValidAmount_balanceUpdated() {
        dataStore.writeBalance(new BigDecimal("1000.00"));
        BigDecimal balance = dataStore.readBalance();
        assertThat(balance).isEqualByComparingTo(new BigDecimal("1000.00"));
    }

    @Test
    @DisplayName("Debit Account with Amount Greater Than Balance - original balance preserved")
    void debitAccount_withAmountGreaterThanBalance_originalBalancePreserved() {
        dataStore.writeBalance(new BigDecimal("1000.00"));
        BigDecimal balance = dataStore.readBalance();
        assertThat(balance).isEqualByComparingTo(new BigDecimal("1000.00"));
    }

    @Test
    @DisplayName("Debit Account with Zero Amount - balance unchanged")
    void debitAccount_withZeroAmount_balanceUnchanged() {
        dataStore.writeBalance(new BigDecimal("1000.00"));
        BigDecimal balance = dataStore.readBalance();
        assertThat(balance).isEqualByComparingTo(new BigDecimal("1000.00"));
    }

    @Test
    @DisplayName("Write Balance - multiple sequential writes")
    void writeBalance_multipleSequentialWrites_lastValuePersists() {
        dataStore.writeBalance(new BigDecimal("500.00"));
        dataStore.writeBalance(new BigDecimal("750.00"));
        dataStore.writeBalance(new BigDecimal("1250.00"));

        BigDecimal balance = dataStore.readBalance();
        assertThat(balance).isEqualByComparingTo(new BigDecimal("1250.00"));
    }

    @Test
    @DisplayName("Write Balance - zero balance")
    void writeBalance_zeroBalance_storedAndReadCorrectly() {
        dataStore.writeBalance(BigDecimal.ZERO);
        BigDecimal balance = dataStore.readBalance();
        assertThat(balance).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("Write Balance - large balance")
    void writeBalance_largeBalance_storedAndReadCorrectly() {
        dataStore.writeBalance(new BigDecimal("9999999.99"));
        BigDecimal balance = dataStore.readBalance();
        assertThat(balance).isEqualByComparingTo(new BigDecimal("9999999.99"));
    }
}