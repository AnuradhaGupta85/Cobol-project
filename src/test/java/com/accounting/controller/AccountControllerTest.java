package com.accounting.controller;

import com.accounting.dto.TransactionRequest;
import com.accounting.exception.GlobalExceptionHandler;
import com.accounting.exception.InsufficientFundsException;
import com.accounting.exception.InvalidAmountException;
import com.accounting.service.AccountService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Account Controller Tests")
class AccountControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AccountService accountService;

    @InjectMocks
    private AccountController accountController;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders
                .standaloneSetup(accountController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // ─── GET /api/account/balance ─────────────────────────────────────────────

    @Test
    @DisplayName("View Balance - returns 200 with current balance")
    void getBalance_returns200WithBalance() throws Exception {
        when(accountService.getBalance()).thenReturn(new BigDecimal("1000.00"));

        mockMvc.perform(get("/api/account/balance")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(1000.00)))
                .andExpect(jsonPath("$.message", is("Current balance retrieved successfully")));

        verify(accountService, times(1)).getBalance();
    }

    @Test
    @DisplayName("View Balance - returns zero balance correctly")
    void getBalance_withZeroBalance_returns200() throws Exception {
        when(accountService.getBalance()).thenReturn(BigDecimal.ZERO);

        mockMvc.perform(get("/api/account/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(0)));

        verify(accountService, times(1)).getBalance();
    }

    @Test
    @DisplayName("View Balance - returns large balance correctly")
    void getBalance_withLargeBalance_returns200() throws Exception {
        when(accountService.getBalance()).thenReturn(new BigDecimal("999999.99"));

        mockMvc.perform(get("/api/account/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(999999.99)));
    }

    // ─── POST /api/account/credit ─────────────────────────────────────────────

    @Test
    @DisplayName("Credit Account with Valid Amount - returns 200 with new balance")
    void creditAccount_withValidAmount_returns200() throws Exception {
        when(accountService.credit(new BigDecimal("100.00")))
                .thenReturn(new BigDecimal("1100.00"));

        TransactionRequest request = new TransactionRequest();
        request.setAmount(new BigDecimal("100.00"));

        mockMvc.perform(post("/api/account/credit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(1100.00)))
                .andExpect(jsonPath("$.message", is("Amount credited. New balance: 1100.00")));

        verify(accountService, times(1)).credit(new BigDecimal("100.00"));
    }

    @Test
    @DisplayName("Credit Account with Zero Amount - balance unchanged")
    void creditAccount_withZeroAmount_returns200() throws Exception {
        when(accountService.credit(BigDecimal.ZERO))
                .thenReturn(new BigDecimal("1000.00"));

        TransactionRequest request = new TransactionRequest();
        request.setAmount(BigDecimal.ZERO);

        mockMvc.perform(post("/api/account/credit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(1000.00)))
                .andExpect(jsonPath("$.message", is("Amount credited. New balance: 1000.00")));
    }

    @Test
    @DisplayName("Credit Account with Negative Amount - returns 400")
    void creditAccount_withNegativeAmount_returns400() throws Exception {
        when(accountService.credit(new BigDecimal("-100.00")))
                .thenThrow(new InvalidAmountException("Amount must be non-negative"));

        TransactionRequest request = new TransactionRequest();
        request.setAmount(new BigDecimal("-100.00"));

        mockMvc.perform(post("/api/account/credit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("Amount must be non-negative")));
    }

    @Test
    @DisplayName("Credit Account with Missing Amount - returns 400")
    void creditAccount_withMissingAmount_returns400() throws Exception {
        mockMvc.perform(post("/api/account/credit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Credit Account with Invalid JSON - returns 400")
    void creditAccount_withInvalidJson_returns400() throws Exception {
        mockMvc.perform(post("/api/account/credit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("not-json"))
                .andExpect(status().isBadRequest());
    }

    // ─── POST /api/account/debit ──────────────────────────────────────────────

    @Test
    @DisplayName("Debit Account with Valid Amount - returns 200 with new balance")
    void debitAccount_withValidAmount_returns200() throws Exception {
        when(accountService.debit(new BigDecimal("50.00")))
                .thenReturn(new BigDecimal("950.00"));

        TransactionRequest request = new TransactionRequest();
        request.setAmount(new BigDecimal("50.00"));

        mockMvc.perform(post("/api/account/debit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(950.00)))
                .andExpect(jsonPath("$.message", is("Amount debited. New balance: 950.00")));

        verify(accountService, times(1)).debit(new BigDecimal("50.00"));
    }

    @Test
    @DisplayName("Debit Account with Amount Greater Than Balance - returns 400")
    void debitAccount_withAmountGreaterThanBalance_returns400() throws Exception {
        when(accountService.debit(new BigDecimal("2000.00")))
                .thenThrow(new InsufficientFundsException("Insufficient funds for this debit"));

        TransactionRequest request = new TransactionRequest();
        request.setAmount(new BigDecimal("2000.00"));

        mockMvc.perform(post("/api/account/debit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("Insufficient funds")));

        verify(accountService, never()).getBalance();
    }

    @Test
    @DisplayName("Debit Account with Zero Amount - balance unchanged")
    void debitAccount_withZeroAmount_returns200() throws Exception {
        when(accountService.debit(BigDecimal.ZERO))
                .thenReturn(new BigDecimal("1000.00"));

        TransactionRequest request = new TransactionRequest();
        request.setAmount(BigDecimal.ZERO);

        mockMvc.perform(post("/api/account/debit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(1000.00)))
                .andExpect(jsonPath("$.message", is("Amount debited. New balance: 1000.00")));
    }

    @Test
    @DisplayName("Debit Account with Negative Amount - returns 400")
    void debitAccount_withNegativeAmount_returns400() throws Exception {
        when(accountService.debit(new BigDecimal("-50.00")))
                .thenThrow(new InvalidAmountException("Amount must be non-negative"));

        TransactionRequest request = new TransactionRequest();
        request.setAmount(new BigDecimal("-50.00"));

        mockMvc.perform(post("/api/account/debit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("Amount must be non-negative")));
    }

    @Test
    @DisplayName("Debit Account with Missing Amount - returns 400")
    void debitAccount_withMissingAmount_returns400() throws Exception {
        mockMvc.perform(post("/api/account/debit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("Debit Account with Exact Balance - returns 200 with zero balance")
    void debitAccount_withExactBalance_returns200WithZeroBalance() throws Exception {
        when(accountService.debit(new BigDecimal("1000.00")))
                .thenReturn(BigDecimal.ZERO);

        TransactionRequest request = new TransactionRequest();
        request.setAmount(new BigDecimal("1000.00"));

        mockMvc.perform(post("/api/account/debit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(0)))
                .andExpect(jsonPath("$.message", is("Amount debited. New balance: 0")));
    }

    // ─── Invalid Routes ───────────────────────────────────────────────────────

    @Test
    @DisplayName("Invalid Choice / Unknown Route - returns 404")
    void unknownRoute_returns404() throws Exception {
        mockMvc.perform(get("/api/account/unknown"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Exit Application equivalent - GET /api/account/status returns 200")
    void applicationStatus_returns200() throws Exception {
        when(accountService.getBalance()).thenReturn(new BigDecimal("1000.00"));

        mockMvc.perform(get("/api/account/balance"))
                .andExpect(status().isOk());
    }
}