package com.indianbank;

import com.indianbank.model.request.CreateAccountRequest;
import com.indianbank.model.request.TransactionRequest;
import com.indianbank.model.response.AccountResponse;
import com.indianbank.service.BankService;
import com.indianbank.store.AccountStore;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class BankServiceTest {

    private BankService bankService;

    @BeforeEach
    void setUp() {
        bankService = new BankService(new AccountStore());
    }

    // ---- helpers ----

    private String createAccount(String name, BigDecimal opening) {
        CreateAccountRequest req = new CreateAccountRequest();
        req.setAccountHolder(name);
        req.setOpeningBalance(opening);
        ResponseEntity<AccountResponse> resp = bankService.createAccount(req);
        assertEquals(HttpStatus.CREATED, resp.getStatusCode());
        return resp.getHeaders().getFirst("X-Account-Id");
    }

    private TransactionRequest txReq(BigDecimal amount) {
        TransactionRequest r = new TransactionRequest();
        r.setAmount(amount);
        return r;
    }

    // ---- create account tests ----

    @Test
    void createAccount_success() {
        CreateAccountRequest req = new CreateAccountRequest();
        req.setAccountHolder("Rahul Sharma");
        req.setOpeningBalance(new BigDecimal("10000"));
        ResponseEntity<AccountResponse> resp = bankService.createAccount(req);
        assertEquals(HttpStatus.CREATED, resp.getStatusCode());
        assertEquals("SUCCESS", resp.getBody().getStatus());
        assertNotNull(resp.getHeaders().getFirst("X-Account-Id"));
    }

    @Test
    void createAccount_blankName_returns400() {
        CreateAccountRequest req = new CreateAccountRequest();
        req.setAccountHolder("   ");
        req.setOpeningBalance(new BigDecimal("5000"));
        ResponseEntity<AccountResponse> resp = bankService.createAccount(req);
        assertEquals(HttpStatus.BAD_REQUEST, resp.getStatusCode());
        assertEquals("ERROR", resp.getBody().getStatus());
    }

    @Test
    void createAccount_zeroBalance_returns422() {
        CreateAccountRequest req = new CreateAccountRequest();
        req.setAccountHolder("Priya");
        req.setOpeningBalance(BigDecimal.ZERO);
        ResponseEntity<AccountResponse> resp = bankService.createAccount(req);
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, resp.getStatusCode());
    }

    // ---- deposit tests ----

    @Test
    void deposit_success() {
        String id = createAccount("Rahul Sharma", new BigDecimal("10000"));
        ResponseEntity<AccountResponse> resp = bankService.deposit(id, txReq(new BigDecimal("5000")));
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertEquals(new BigDecimal("15000"), resp.getBody().getBalance());
        assertEquals("DEPOSIT SUCCESSFUL!", resp.getBody().getMessage());
    }

    @Test
    void deposit_zeroAmount_returns422() {
        String id = createAccount("Rahul", new BigDecimal("10000"));
        ResponseEntity<AccountResponse> resp = bankService.deposit(id, txReq(BigDecimal.ZERO));
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, resp.getStatusCode());
    }

    @Test
    void deposit_accountNotFound_returns404() {
        ResponseEntity<AccountResponse> resp = bankService.deposit("nonexistent", txReq(new BigDecimal("500")));
        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
    }

    // ---- withdraw tests ----

    @Test
    void withdraw_success() {
        String id = createAccount("Priya Gupta", new BigDecimal("8000"));
        ResponseEntity<AccountResponse> resp = bankService.withdraw(id, txReq(new BigDecimal("3000")));
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertEquals(new BigDecimal("5000"), resp.getBody().getBalance());
        assertEquals("WITHDRAWAL SUCCESSFUL!", resp.getBody().getMessage());
    }

    @Test
    void withdraw_insufficientFunds_returns409() {
        String id = createAccount("Sana Khan", new BigDecimal("2000"));
        ResponseEntity<AccountResponse> resp = bankService.withdraw(id, txReq(new BigDecimal("9000")));
        assertEquals(HttpStatus.CONFLICT, resp.getStatusCode());
        assertEquals("FAILED", resp.getBody().getStatus());
        assertTrue(resp.getBody().getMessage().contains("Insufficient Funds"));
    }

    @Test
    void withdraw_zeroAmount_returns422() {
        String id = createAccount("Amit", new BigDecimal("5000"));
        ResponseEntity<AccountResponse> resp = bankService.withdraw(id, txReq(BigDecimal.ZERO));
        assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, resp.getStatusCode());
    }

    // ---- balance tests ----

    @Test
    void checkBalance_success() {
        String id = createAccount("Amit Kumar", new BigDecimal("20000"));
        ResponseEntity<AccountResponse> resp = bankService.checkBalance(id);
        assertEquals(HttpStatus.OK, resp.getStatusCode());
        assertEquals(new BigDecimal("20000"), resp.getBody().getBalance());
        assertTrue(resp.getBody().getMessage().contains("ACCOUNT STATEMENT"));
        assertTrue(resp.getBody().getMessage().contains("ACTIVE"));
    }

    @Test
    void checkBalance_accountNotFound_returns404() {
        ResponseEntity<AccountResponse> resp = bankService.checkBalance("ghost-id");
        assertEquals(HttpStatus.NOT_FOUND, resp.getStatusCode());
    }
}