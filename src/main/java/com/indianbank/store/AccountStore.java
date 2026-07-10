package com.indianbank.store;

import com.indianbank.model.Account;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory store for accounts, keyed by a generated accountId (UUID).
 *
 * The original COBOL program was single-session (one account per run).
 * The REST API allows multiple named accounts to coexist, while keeping
 * zero persistence overhead — matching the spirit of the original program.
 */
@Component
public class AccountStore {

    private final Map<String, Account> store = new ConcurrentHashMap<>();

    public String save(Account account) {
        String id = UUID.randomUUID().toString();
        store.put(id, account);
        return id;
    }

    public Optional<Account> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    public void update(String id, Account account) {
        store.put(id, account);
    }
}