package com.indianbank.dto;

import java.util.List;

public class ListAccountsResponse {

    private List<AccountInfo> accounts;
    private int totalCount;
    private String message;

    public ListAccountsResponse() {}

    public ListAccountsResponse(List<AccountInfo> accounts, String message) {
        this.accounts = accounts;
        this.totalCount = accounts.size();
        this.message = message;
    }

    public List<AccountInfo> getAccounts() {
        return accounts;
    }

    public void setAccounts(List<AccountInfo> accounts) {
        this.accounts = accounts;
    }

    public int getTotalCount() {
        return totalCount;
    }

    public void setTotalCount(int totalCount) {
        this.totalCount = totalCount;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    /**
     * Inner class for individual account info in the list.
     */
    public static class AccountInfo {
        private String accountId;
        private String accountHolder;
        private java.math.BigDecimal balance;

        public AccountInfo() {}

        public AccountInfo(String accountId, String accountHolder, java.math.BigDecimal balance) {
            this.accountId = accountId;
            this.accountHolder = accountHolder;
            this.balance = balance;
        }

        public String getAccountId() {
            return accountId;
        }

        public void setAccountId(String accountId) {
            this.accountId = accountId;
        }

        public String getAccountHolder() {
            return accountHolder;
        }

        public void setAccountHolder(String accountHolder) {
            this.accountHolder = accountHolder;
        }

        public java.math.BigDecimal getBalance() {
            return balance;
        }

        public void setBalance(java.math.BigDecimal balance) {
            this.balance = balance;
        }
    }
}
