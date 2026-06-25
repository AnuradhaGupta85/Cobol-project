package com.accounting.service;

import com.accounting.data.DataStore;
import com.accounting.exception.InsufficientFundsException;
import com.accounting.exception.InvalidAmountException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Account Management System")
class AccountServiceTest {

    @Mock
    private DataStore dataStore;

    @InjectMocks
    private AccountService accountService;

    @BeforeEach
    void setUp() {
        // Reset mock before each test
        reset(dataStore);
    }

    // ─── View Balance ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("View Current Balance")
    void viewBalance_returnsCurrentBalance() {
        when(dataStore.readBalance()).thenReturn(new BigDecimal("1000.00"));

        BigDecimal balance = accountService.getBalance();

        assertThat(balance).isEqualByComparingTo(new BigDecimal("1000.00"));
        verify(dataStore, times(1)).readBalance();
    }

    @Test
    @DisplayName("Read Balance - returns stored balance")
    void readBalance_returnsStoredBalance() {
        when(dataStore.readBalance()).thenReturn(new BigDecimal("1000.00"));

        BigDecimal balance = accountService.getBalance();

        assertThat(balance).isEqualByComparingTo(new BigDecimal("1000.00"));
    }

    @Test
    @DisplayName("Write Balance - updates balance correctly")
    void writeBalance_updatesBalanceCorrectly() {
        when(dataStore.readBalance()).thenReturn(new BigDecimal("1000.00"));
        doNothing().when(dataStore).writeBalance(any(BigDecimal.class));

        accountService.credit(new BigDecimal("500.00"));

        verify(dataStore).writeBalance(new BigDecimal("1500.00"));
    }

    // ─── Credit Account ───────────────────────────────────────────────────────

    @Test
    @DisplayName("Credit Account with Valid Amount")
    void creditAccount_withValidAmount_updatesBalance() {
        when(dataStore.readBalance()).thenReturn(new BigDecimal("1000.00"));
        doNothing().when(dataStore).writeBalance(any(BigDecimal.class));

        BigDecimal newBalance = accountService.credit(new BigDecimal("100.00"));

        assertThat(newBalance).isEqualByComparingTo(new BigDecimal("1100.00"));
        verify(dataStore).writeBalance(new BigDecimal("1100.00"));
    }

    @Test
    @DisplayName("Credit Account with Zero Amount")
    void creditAccount_withZeroAmount_balanceUnchanged() {
        when(dataStore.readBalance()).thenReturn(new BigDecimal("1000.00"));
        doNothing().when(dataStore).writeBalance(any(BigDecimal.class));

        BigDecimal newBalance = accountService.credit(BigDecimal.ZERO);

        assertThat(newBalance).isEqualByComparingTo(new BigDecimal("1000.00"));
        verify(dataStore).writeBalance(new BigDecimal("1000.00"));
    }

    @Test
    @DisplayName("Credit Account with Large Amount")
    void creditAccount_withLargeAmount_updatesBalance() {
        when(dataStore.readBalance()).thenReturn(new BigDecimal("1000.00"));
        doNothing().when(dataStore).writeBalance(any(BigDecimal.class));

        BigDecimal newBalance = accountService.credit(new BigDecimal("999999.99"));

        assertThat(newBalance).isEqualByComparingTo(new BigDecimal("1000999.99"));
        verify(dataStore).writeBalance(new BigDecimal("1000999.99"));
    }

    @Test
    @DisplayName("Credit Account with Negative Amount throws InvalidAmountException")
    void creditAccount_withNegativeAmount_throwsInvalidAmountException() {
        assertThatThrownBy(() -> accountService.credit(new BigDecimal("-100.00")))
                .isInstanceOf(InvalidAmountException.class)
                .hasMessageContaining("Amount must be non-negative");

        verify(dataStore, never()).readBalance();
        verify(dataStore, never()).writeBalance(any());
    }

    @Test
    @DisplayName("Credit Account with Null Amount throws InvalidAmountException")
    void creditAccount_withNullAmount_throwsInvalidAmountException() {
        assertThatThrownBy(() -> accountService.credit(null))
                .isInstanceOf(InvalidAmountException.class);

        verify(dataStore, never()).readBalance();
        verify(dataStore, never()).writeBalance(any());
    }

    // ─── Debit Account ────────────────────────────────────────────────────────

    @Test
    @DisplayName("Debit Account with Valid Amount")
    void debitAccount_withValidAmount_updatesBalance() {
        when(dataStore.readBalance()).thenReturn(new BigDecimal("1000.00"));
        doNothing().when(dataStore).writeBalance(any(BigDecimal.class));

        BigDecimal newBalance = accountService.debit(new BigDecimal("50.00"));

        assertThat(newBalance).isEqualByComparingTo(new BigDecimal("950.00"));
        verify(dataStore).writeBalance(new BigDecimal("950.00"));
    }

    @Test
    @DisplayName("Debit Account with Amount Greater Than Balance")
    void debitAccount_withAmountGreaterThanBalance_throwsInsufficientFundsException() {
        when(dataStore.readBalance()).thenReturn(new BigDecimal("1000.00"));

        assertThatThrownBy(() -> accountService.debit(new BigDecimal("2000.00")))
                .isInstanceOf(InsufficientFundsException.class)
                .hasMessageContaining("Insufficient funds");

        verify(dataStore, never()).writeBalance(any());
    }

    @Test
    @DisplayName("Debit Account with Zero Amount")
    void debitAccount_withZeroAmount_balanceUnchanged() {
        when(dataStore.readBalance()).thenReturn(new BigDecimal("1000.00"));
        doNothing().when(dataStore).writeBalance(any(BigDecimal.class));

        BigDecimal newBalance = accountService.debit(BigDecimal.ZERO);

        assertThat(newBalance).isEqualByComparingTo(new BigDecimal("1000.00"));
        verify(dataStore).writeBalance(new BigDecimal("1000.00"));
    }

    @Test
    @DisplayName("Debit Account with Negative Amount throws InvalidAmountException")
    void debitAccount_withNegativeAmount_throwsInvalidAmountException() {
        assertThatThrownBy(() -> accountService.debit(new BigDecimal("-50.00")))
                .isInstanceOf(InvalidAmountException.class)
                .hasMessageContaining("Amount must be non-negative");

        verify(dataStore, never()).readBalance();
        verify(dataStore, never()).writeBalance(any());
    }

    @Test
    @DisplayName("Debit Account with Exact Balance Amount - balance becomes zero")
    void debitAccount_withExactBalance_balanceBecomesZero() {
        when(dataStore.readBalance()).thenReturn(new BigDecimal("1000.00"));
        doNothing().when(dataStore).writeBalance(any(BigDecimal.class));

        BigDecimal newBalance = accountService.debit(new BigDecimal("1000.00"));

        assertThat(newBalance).isEqualByComparingTo(BigDecimal.ZERO);
        verify(dataStore).writeBalance(new BigDecimal("0.00"));
    }

    @Test
    @DisplayName("Debit Account with Null Amount throws InvalidAmountException")
    void debitAccount_withNullAmount_throwsInvalidAmountException() {
        assertThatThrownBy(() -> accountService.debit(null))
                .isInstanceOf(InvalidAmountException.class);

        verify(dataStore, never()).readBalance();
        verify(dataStore, never()).writeBalance(any());
    }

    // ─── Sequential Operations ────────────────────────────────────────────────

    @Test
    @DisplayName("Sequential credit then debit operations")
    void sequentialCreditThenDebit_correctBalance() {
        when(dataStore.readBalance())
                .thenReturn(new BigDecimal("1000.00"))
                .thenReturn(new BigDecimal("1100.00"));
        doNothing().when(dataStore).writeBalance(any(BigDecimal.class));

        BigDecimal afterCredit = accountService.credit(new BigDecimal("100.00"));
        assertThat(afterCredit).isEqualByComparingTo(new BigDecimal("1100.00"));

        BigDecimal afterDebit = accountService.debit(new BigDecimal("50.00"));
        assertThat(afterDebit).isEqualByComparingTo(new BigDecimal("1050.00"));

        verify(dataStore).writeBalance(new BigDecimal("1100.00"));
        verify(dataStore).writeBalance(new BigDecimal("1050.00"));
    }
}