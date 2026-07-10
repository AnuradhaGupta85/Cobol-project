package com.indianbank.service;

import com.indianbank.dto.*;
import com.indianbank.exception.AccountNotFoundException;
import com.indianbank.exception.InsufficientFundsException;
import com.indianbank.store.AccountStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class BankAccountServiceTest {

    private BankAccountService service;

    @BeforeEach
    void setUp() {
        service = new BankAccountService(new AccountStore());
    }

    // ── createAccount tests ──────────────────────────────────────────────────

    @Test
    void createAccount_success() {
        CreateAccountRequest req = new CreateAccountRequest();
        req.setAccountHolderName("Rahul Sharma");
        req.setOpeningBalance(new BigDecimal("10000.00"));

        CreateAccountResponse res = service.createAccount(req);

        assertNotNull(res.getAccountId());
        assertEquals("Rahul Sharma", res.getAccountHolder());
        assertEquals(new BigDecimal("10000.00"), res.getBalance());
        assertTrue(res.getMessage().contains("Your Account is Ready"));
    }

    @Test
    void createAccount_blankName_throws() {
        CreateAccountRequest req = new CreateAccountRequest();
        req.setAccountHolderName("   ");
        req.setOpeningBalance(new BigDecimal("5000.00"));

        assertThrows(IllegalArgumentException.class, () -> service.createAccount(req));
    }

    @Test
    void createAccount_zeroBalance_throws() {
        CreateAccountRequest req = new CreateAccountRequest();
        req.setAccountHolderName("Rahul Sharma");
        req.setOpeningBalance(BigDecimal.ZERO);

        assertThrows(IllegalArgumentException.class, () -> service.createAccount(req));
    }

    // ── deposit tests ────────────────────────────────────────────────────────

    @Test
    void deposit_success() {
        String id = createTestAccount("Priya Gupta", "8000.00");

        DepositRequest req = new DepositRequest();
        req.setAmount(new BigDecimal("2000.00"));

        DepositResponse res = service.deposit(id, req);

        assertEquals("DEPOSIT SUCCESSFUL", res.getStatus());
        assertEquals(new BigDecimal("2000.00"), res.getAmountDeposited());
        assertEquals(new BigDecimal("10000.00"), res.getNewBalance());
    }

    @Test
    void deposit_zeroAmount_throws() {
        String id = createTestAccount("Priya Gupta", "8000.00");

        DepositRequest req = new DepositRequest();
        req.setAmount(BigDecimal.ZERO);

        assertThrows(IllegalArgumentException.class, () -> service.deposit(id, req));
    }

    @Test
    void deposit_invalidAccountId_throws() {
        DepositRequest req = new DepositRequest();
        req.setAmount(new BigDecimal("1000.00"));

        assertThrows(AccountNotFoundException.class, () -> service.deposit("invalid-id", req));
    }

    // ── withdraw tests ───────────────────────────────────────────────────────

    @Test
    void withdraw_success() {
        String id = createTestAccount("Amit Kumar", "20000.00");

        WithdrawRequest req = new WithdrawRequest();
        req.setAmount(new BigDecimal("5000.00"));

        WithdrawResponse res = service.withdraw(id, req);

        assertEquals("WITHDRAWAL SUCCESSFUL", res.getStatus());
        assertEquals(new BigDecimal("5000.00"), res.getAmountWithdrawn());
        assertEquals(new BigDecimal("15000.00"), res.getNewBalance());
    }

    @Test
    void withdraw_insufficientFunds_throws() {
        String id = createTestAccount("Sana Khan", "2000.00");

        WithdrawRequest req = new WithdrawRequest();
        req.setAmount(new BigDecimal("9000.00"));

        InsufficientFundsException ex = assertThrows(
                InsufficientFundsException.class, () -> service.withdraw(id, req));

        assertEquals("Sana Khan", ex.getAccountHolder());
        assertEquals(new BigDecimal("9000.00"), ex.getRequestedAmount());
        assertEquals(new BigDecimal("2000.00"), ex.getAvailableBalance());
    }

    @Test
    void withdraw_zeroAmount_throws() {
        String id = createTestAccount("Sana Khan", "2000.00");

        WithdrawRequest req = new WithdrawRequest();
        req.setAmount(BigDecimal.ZERO);

        assertThrows(IllegalArgumentException.class, () -> service.withdraw(id, req));
    }

    // ── getBalance tests ─────────────────────────────────────────────────────

    @Test
    void getBalance_success() {
        String id = createTestAccount("Amit Kumar", "20000.00");

        BalanceResponse res = service.getBalance(id);

        assertEquals("Amit Kumar", res.getAccountHolder());
        assertEquals(new BigDecimal("20000.00"), res.getCurrentBalance());
        assertEquals("ACTIVE", res.getAccountStatus());
    }

    @Test
    void getBalance_invalidAccountId_throws() {
        assertThrows(AccountNotFoundException.class, () -> service.getBalance("no-such-id"));
    }

    // ── Helper ───────────────────────────────────────────────────────────────

    private String createTestAccount(String name, String balance) {
        CreateAccountRequest req = new CreateAccountRequest();
        req.setAccountHolderName(name);
        req.setOpeningBalance(new BigDecimal(balance));
        return service.createAccount(req).getAccountId();
    }
}