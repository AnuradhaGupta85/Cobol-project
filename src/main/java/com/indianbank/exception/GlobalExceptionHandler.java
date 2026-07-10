package com.indianbank.exception;

import com.indianbank.dto.ErrorResponse;
import com.indianbank.dto.WithdrawResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

    /**
     * Handles bean-validation errors (e.g. @NotBlank, @DecimalMin).
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
        List<String> messages = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .collect(Collectors.toList());

        ErrorResponse error = new ErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                "Validation Failed",
                messages
        );
        return ResponseEntity.badRequest().body(error);
    }

    /**
     * Handles business-level illegal argument errors (blank name, zero balance, zero amount).
     * Maps to COBOL: [!] validation messages.
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
        ErrorResponse error = new ErrorResponse(
                HttpStatus.UNPROCESSABLE_ENTITY.value(),
                "Invalid Input",
                List.of(ex.getMessage())
        );
        return ResponseEntity.unprocessableEntity().body(error);
    }

    /**
     * Handles insufficient funds — maps to COBOL WITHDRAW-PARA TRANSACTION FAILED block.
     */
    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<WithdrawResponse> handleInsufficientFunds(InsufficientFundsException ex) {
        WithdrawResponse response = new WithdrawResponse();
        response.setStatus("TRANSACTION FAILED");
        response.setAccountHolder(ex.getAccountHolder());
        response.setAmountRequested(ex.getRequestedAmount());
        response.setAvailableBalance(ex.getAvailableBalance());
        response.setMessage("[X] TRANSACTION FAILED!");
        response.setReason("Insufficient Funds!");
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).body(response);
    }

    /**
     * Handles account-not-found errors.
     */
    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleAccountNotFound(AccountNotFoundException ex) {
        ErrorResponse error = new ErrorResponse(
                HttpStatus.NOT_FOUND.value(),
                "Account Not Found",
                List.of(ex.getMessage())
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    /**
     * Catch-all handler.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGeneral(Exception ex) {
        ErrorResponse error = new ErrorResponse(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                "Internal Server Error",
                List.of(ex.getMessage())
        );
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
    }
}