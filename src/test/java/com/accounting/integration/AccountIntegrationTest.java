package com.accounting.integration;

import com.accounting.data.DataStore;
import com.accounting.dto.TransactionRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Full Spring Boot integration tests — loads complete application context.
 * Mirrors the end-to-end flow of the Node.js tests combined.
 */
@SpringBootTest
@AutoConfigureMockMvc
@DisplayName("Account Integration Tests")
class AccountIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private DataStore dataStore;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        // Reset balance to 1000.00 before each test — mirrors beforeEach in Node.js tests
        dataStore.writeBalance(new BigDecimal("1000.00"));
    }

    // ─── View Balance ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("View Balance - returns current balance of 1000.00")
    void viewBalance_returnsCurrentBalance() throws Exception {
        mockMvc.perform(get("/api/account/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(1000.00)))
                .andExpect(jsonPath("$.message", is("Current balance retrieved successfully")));
    }

    // ─── Credit Account ───────────────────────────────────────────────────────

    @Test
    @DisplayName("Credit Account with Valid Amount - balance becomes 1100.00")
    void creditAccount_withValidAmount_balanceBecomes1100() throws Exception {
        TransactionRequest request = new TransactionRequest(new BigDecimal("100.00"));

        mockMvc.perform(post("/api/account/credit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(1100.00)))
                .andExpect(jsonPath("$.message", is("Amount credited. New balance: 1100.00")));
    }

    @Test
    @DisplayName("Credit Account with Zero Amount - balance stays 1000.00")
    void creditAccount_withZeroAmount_balanceStays1000() throws Exception {
        TransactionRequest request = new TransactionRequest(BigDecimal.ZERO);

        mockMvc.perform(post("/api/account/credit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(1000.00)));
    }

    // ─── Debit Account ────────────────────────────────────────────────────────

    @Test
    @DisplayName("Debit Account with Valid Amount - balance becomes 950.00")
    void debitAccount_withValidAmount_balanceBecomes950() throws Exception {
        TransactionRequest request = new TransactionRequest(new BigDecimal("50.00"));

        mockMvc.perform(post("/api/account/debit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(950.00)))
                .andExpect(jsonPath("$.message", is("Amount debited. New balance: 950.00")));
    }

    @Test
    @DisplayName("Debit Account with Amount Greater Than Balance - returns 400 Insufficient Funds")
    void debitAccount_withAmountGreaterThanBalance_returns400() throws Exception {
        TransactionRequest request = new TransactionRequest(new BigDecimal("2000.00"));

        mockMvc.perform(post("/api/account/debit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("Insufficient funds")));
    }

    @Test
    @DisplayName("Debit Account with Zero Amount - balance stays 1000.00")
    void debitAccount_withZeroAmount_balanceStays1000() throws Exception {
        TransactionRequest request = new TransactionRequest(BigDecimal.ZERO);

        mockMvc.perform(post("/api/account/debit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(1000.00)));
    }

    // ─── Sequential Operations (mirrors main.test.js flow) ───────────────────

    @Test
    @DisplayName("Sequential: credit then debit - correct final balance")
    void sequential_creditThenDebit_correctFinalBalance() throws Exception {
        // Credit 100 -> balance = 1100
        mockMvc.perform(post("/api/account/credit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new TransactionRequest(new BigDecimal("100.00")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(1100.00)));

        // Debit 50 -> balance = 1050
        mockMvc.perform(post("/api/account/debit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new TransactionRequest(new BigDecimal("50.00")))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(1050.00)));

        // Verify final balance
        mockMvc.perform(get("/api/account/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(1050.00)));
    }

    @Test
    @DisplayName("Sequential: multiple credits - accumulates correctly")
    void sequential_multipleCredits_accumulatesCorrectly() throws Exception {
        for (int i = 0; i < 3; i++) {
            mockMvc.perform(post("/api/account/credit")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(
                                    new TransactionRequest(new BigDecimal("100.00")))))
                    .andExpect(status().isOk());
        }

        // Final balance should be 1000 + 300 = 1300
        mockMvc.perform(get("/api/account/balance"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance", is(1300.00)));
    }

    @Test
    @DisplayName("Invalid Choice equivalent - unknown endpoint returns 404")
    void invalidChoice_unknownEndpoint_returns404() throws Exception {
        mockMvc.perform(get("/api/account/unknown"))
                .andExpect(status().isNotFound());
    }

    @Test
    @DisplayName("Exit equivalent - application remains healthy after operations")
    void exit_applicationRemainsHealthy() throws Exception {
        // Perform an operation then verify balance still accessible
        mockMvc.perform(get("/api/account/balance"))
                .andExpect(status().isOk());
    }

    // ─── Input Validation ─────────────────────────────────────────────────────

    @Test
    @DisplayName("Credit with negative amount - returns 400")
    void credit_withNegativeAmount_returns400() throws Exception {
        TransactionRequest request = new TransactionRequest(new BigDecimal("-100.00"));

        mockMvc.perform(post("/api/account/credit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("Amount must be non-negative")));
    }

    @Test
    @DisplayName("Debit with negative amount - returns 400")
    void debit_withNegativeAmount_returns400() throws Exception {
        TransactionRequest request = new TransactionRequest(new BigDecimal("-50.00"));

        mockMvc.perform(post("/api/account/debit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error", containsString("Amount must be non-negative")));
    }

    @Test
    @DisplayName("Credit with invalid JSON body - returns 400")
    void credit_withInvalidJson_returns400() throws Exception {
        mockMvc.perform(post("/api/account/credit")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("not-valid-json"))
                .andExpect(status().isBadRequest());
    }
}