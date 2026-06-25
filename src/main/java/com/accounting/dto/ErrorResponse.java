package com.accounting.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Response DTO for error conditions.
 */
public class ErrorResponse {

    @JsonProperty("error")
    private String error;

    @JsonProperty("status")
    private int status;

    public ErrorResponse() {}

    public ErrorResponse(String error, int status) {
        this.error = error;
        this.status = status;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }
}