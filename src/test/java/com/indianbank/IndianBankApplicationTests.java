package com.indianbank;

import com.indianbank.model.AccountRequest;
import com.indianbank.model.AccountResponse;
import com.indianbank.service.BankService;
import com.indianbank.exception.BankException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class IndianBankApplicationTests {

    @Autowired
    private BankService bankService;

    // ── Example 1: Deposit ────────────────────────────────────────────────────
    @Test
    void testDeposit() {
        AccountRequest req = new AccountRequest("Rahul Sharma", 10000.0, 1, 5000.0);
        AccountResponse res = bankService.processTransaction(req);

        assertTrue(res.isSuccess());
        assertEquals("DEPOSIT", res.getOperation());
        assertEquals(15000.0, res.getNewBalance());
        assertTrue(res.getFormattedOutput().contains("DEPOSIT SUCCESSFUL!"));
        assertTrue(res.getFormattedOutput().contains("Rs 5000.00"));
        assertTrue(res.getFormattedOutput().contains("Rs 15000.00"));
    }

    // ── Example 2: Withdraw ───────────────────────────────────────────────────
    @Test
    void testWithdraw() {
        AccountRequest req = new AccountRequest("Priya Gupta", 8000.0, 2, 3000.0);
        AccountResponse res = bankService.processTransaction(req);

        assertTrue(res.isSuccess());
        assertEquals("WITHDRAW", res.getOperation());
        assertEquals(5000.0, res.getNewBalance());
        assertTrue(res.getFormattedOutput().contains("WITHDRAWAL SUCCESSFUL!"));
        assertTrue(res.getFormattedOutput().contains("Rs 3000.00"));
        assertTrue(res.getFormattedOutput().contains("Rs 5000.00"));
    }

    // ── Example 3: Balance Check ──────────────────────────────────────────────
    @Test
    void testBalanceCheck() {
        AccountRequest req = new AccountRequest("Amit Kumar", 20000.0, 3, null);
        AccountResponse res = bankService.processTransaction(req);

        assertTrue(res.isSuccess());
        assertEquals("BALANCE_CHECK", res.getOperation());
        assertEquals(20000.0, res.getNewBalance());
        assertTrue(res.getFormattedOutput().contains("ACCOUNT STATEMENT"));
        assertTrue(res.getFormattedOutput().contains("Rs 20000.00"));
        assertEquals("ACTIVE", res.getStatus());
    }

    // ── Example 4: Insufficient Funds ────────────────────────────────────────
    @Test
    void testInsufficientFunds() {
        AccountRequest req = new AccountRequest("Sana Khan", 2000.0, 2, 9000.0);
        AccountResponse res = bankService.processTransaction(req);

        assertFalse(res.isSuccess());
        assertEquals("WITHDRAW", res.getOperation());
        assertEquals("FAILED", res.getStatus());
        assertTrue(res.getFormattedOutput().contains("TRANSACTION FAILED!"));
        assertTrue(res.getFormattedOutput().contains("Insufficient Funds!"));
    }

    // ── Validation: Blank Name ────────────────────────────────────────────────
    @Test
    void testBlankName() {
        AccountRequest req = new AccountRequest("  ", 10000.0, 1, 500.0);
        BankException ex = assertThrows(BankException.class,
                () -> bankService.processTransaction(req));
        assertEquals("Name cannot be blank!", ex.getMessage());
        assertEquals("INVALID_NAME", ex.getErrorCode());
    }

    // ── Validation: Zero Opening Balance ─────────────────────────────────────
    @Test
    void testZeroOpeningBalance() {
        AccountRequest req = new AccountRequest("Test User", 0.0, 1, 500.0);
        BankException ex = assertThrows(BankException.class,
                () -> bankService.processTransaction(req));
        assertEquals("Opening Balance cannot be 0!", ex.getMessage());
        assertEquals("INVALID_OPENING_BALANCE", ex.getErrorCode());
    }

    // ── Validation: Invalid Choice ────────────────────────────────────────────
    @Test
    void testInvalidChoice() {
        AccountRequest req = new AccountRequest("Test User", 10000.0, 5, null);
        BankException ex = assertThrows(BankException.class,
                () -> bankService.processTransaction(req));
        assertEquals("Invalid Choice! Please enter 1, 2 or 3 only.", ex.getMessage());
        assertEquals("INVALID_CHOICE", ex.getErrorCode());
    }

    // ── Validation: Zero Amount ───────────────────────────────────────────────
    @Test
    void testZeroAmount() {
        AccountRequest req = new AccountRequest("Test User", 10000.0, 1, 0.0);
        BankException ex = assertThrows(BankException.class,
                () -> bankService.processTransaction(req));
        assertEquals("Amount cannot be 0 or blank!", ex.getMessage());
        assertEquals("INVALID_AMOUNT", ex.getErrorCode());
    }
}