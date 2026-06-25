package com.indianbank.bankaccount;

import com.indianbank.bankaccount.dto.CreateAccountRequest;
import com.indianbank.bankaccount.dto.AccountResponse;
import com.indianbank.bankaccount.dto.TransactionRequest;
import com.indianbank.bankaccount.dto.TransactionResponse;
import com.indianbank.bankaccount.exception.InsufficientFundsException;
import com.indianbank.bankaccount.repository.AccountRepository;
import com.indianbank.bankaccount.service.AccountService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AccountServiceTest {

    private AccountService accountService;

    @BeforeEach
    void setUp() {
        accountService = new AccountService(new AccountRepository());
    }

    @Test
    void testCreateAccount_success() {
        CreateAccountRequest req = new CreateAccountRequest();
        req.setAccountHolder("Shailesh");
        req.setOpeningBalance(new BigDecimal("5000.00"));

        AccountResponse response = accountService.createAccount(req);

        assertNotNull(response.getAccountId());
        assertEquals("Shailesh", response.getAccountHolder());
        assertEquals(new BigDecimal("5000.00"), response.getBalance());
        assertEquals("ACTIVE", response.getStatus());
    }

    @Test
    void testCreateAccount_blankName_throwsException() {
        CreateAccountRequest req = new CreateAccountRequest();
        req.setAccountHolder("   ");
        req.setOpeningBalance(new BigDecimal("1000.00"));

        assertThrows(IllegalArgumentException.class, () -> accountService.createAccount(req));
    }

    @Test
    void testCreateAccount_zeroBalance_throwsException() {
        CreateAccountRequest req = new CreateAccountRequest();
        req.setAccountHolder("Shailesh");
        req.setOpeningBalance(BigDecimal.ZERO);

        assertThrows(IllegalArgumentException.class, () -> accountService.createAccount(req));
    }

    @Test
    void testDeposit_success() {
        String accountId = createTestAccount("1000.00");

        TransactionRequest req = new TransactionRequest();
        req.setAmount(new BigDecimal("500.00"));

        TransactionResponse response = accountService.deposit(accountId, req);

        assertEquals(new BigDecimal("1500.00"), response.getNewBalance());
        assertEquals("DEPOSIT", response.getTransactionType());
        assertEquals("SUCCESS", response.getStatus());
    }

    @Test
    void testWithdraw_success() {
        String accountId = createTestAccount("1000.00");

        TransactionRequest req = new TransactionRequest();
        req.setAmount(new BigDecimal("300.00"));

        TransactionResponse response = accountService.withdraw(accountId, req);

        assertEquals(new BigDecimal("700.00"), response.getNewBalance());
        assertEquals("WITHDRAWAL", response.getTransactionType());
        assertEquals("SUCCESS", response.getStatus());
    }

    @Test
    void testWithdraw_insufficientFunds_throwsException() {
        String accountId = createTestAccount("500.00");

        TransactionRequest req = new TransactionRequest();
        req.setAmount(new BigDecimal("1000.00"));

        assertThrows(InsufficientFundsException.class, () -> accountService.withdraw(accountId, req));
    }

    @Test
    void testGetBalance() {
        String accountId = createTestAccount("2500.50");

        AccountResponse response = accountService.getBalance(accountId);

        assertEquals(new BigDecimal("2500.50"), response.getBalance());
        assertEquals("ACTIVE", response.getStatus());
    }

    // ── Helper ──────────────────────────────────────────────────────────────

    private String createTestAccount(String balance) {
        CreateAccountRequest req = new CreateAccountRequest();
        req.setAccountHolder("Test User");
        req.setOpeningBalance(new BigDecimal(balance));
        AccountResponse response = accountService.createAccount(req);
        return response.getAccountId();
    }
}