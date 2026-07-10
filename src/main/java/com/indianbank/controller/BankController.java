package com.indianbank.controller;

import com.indianbank.model.AccountRequest;
import com.indianbank.model.AccountResponse;
import com.indianbank.service.BankService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/bank")
public class BankController {

    private final BankService bankService;

    public BankController(BankService bankService) {
        this.bankService = bankService;
    }

    /**
     * Single endpoint that handles all three operations:
     *   choice = 1  →  Deposit
     *   choice = 2  →  Withdraw
     *   choice = 3  →  Balance Check
     *
     * All validation, routing, and error handling is encapsulated inside
     * the service layer, exactly mirroring the COBOL program's single-run
     * flow.
     */
    @PostMapping("/transaction")
    public ResponseEntity<AccountResponse> processTransaction(
            @RequestBody AccountRequest request) {

        AccountResponse response = bankService.processTransaction(request);

        // Withdrawal with insufficient funds returns HTTP 422 (Unprocessable Entity)
        // so the client can distinguish a business-rule failure from a success.
        if (!response.isSuccess() && "WITHDRAW".equals(response.getOperation())) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response);
        }

        return ResponseEntity.ok(response);
    }
}