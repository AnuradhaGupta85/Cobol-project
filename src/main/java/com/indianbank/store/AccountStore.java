package com.indianbank.store;

import com.indianbank.model.Account;
import org.springframework.stereotype.Component;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory account store — mirrors COBOL WORKING-STORAGE state.
 * Each account is keyed by its generated accountId.
 */
@Component
public class AccountStore {

    private final Map<String, Account> accounts = new ConcurrentHashMap<>();

    public void save(Account account) {
        accounts.put(account.getAccountId(), account);
    }

    public Optional<Account> findById(String accountId) {
        return Optional.ofNullable(accounts.get(accountId));
    }

    public boolean existsById(String accountId) {
        return accounts.containsKey(accountId);
    }

    public Collection<Account> findAll() {
        return accounts.values();
    }

    public void deleteById(String accountId) {
        accounts.remove(accountId);
    }
}
