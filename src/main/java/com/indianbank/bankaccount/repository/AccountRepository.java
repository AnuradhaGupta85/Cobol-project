package com.indianbank.bankaccount.repository;

import com.indianbank.bankaccount.model.Account;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory account store (mirrors COBOL's WORKING-STORAGE variables).
 * Supports multiple concurrent accounts via a thread-safe map.
 */
@Repository
public class AccountRepository {

    private final Map<String, Account> store = new ConcurrentHashMap<>();

    public Account save(Account account) {
        store.put(account.getAccountId(), account);
        return account;
    }

    public Optional<Account> findById(String accountId) {
        return Optional.ofNullable(store.get(accountId));
    }

    public Collection<Account> findAll() {
        return store.values();
    }

    public boolean existsById(String accountId) {
        return store.containsKey(accountId);
    }
}