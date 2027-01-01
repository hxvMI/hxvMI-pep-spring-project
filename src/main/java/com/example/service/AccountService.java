package com.example.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.example.entity.Account;
import com.example.repository.AccountRepository;

/** Handles account validation, persistence, and registration and login responses. */
@Service
public class AccountService {

    @Autowired
    private AccountRepository accountRepository;

    public ResponseEntity<Account> createUser(Account account) {
        boolean validInput = checkInput(account);

        if (validInput == false) return ResponseEntity.status(409).build();

        Account savedAccount = accountRepository.save(account);
        return ResponseEntity.status(200).body(savedAccount);
    }

    private boolean checkInput(Account account) {
        if (account.getUsername() == null || account.getUsername().trim().isEmpty()) return false;

        if (account.getPassword() == null || account.getPassword().length() < 4) return false;

        if (availableUsername(account.getUsername())) // Reject duplicate usernames.
            return false;

        return true;
    }

    /** Returns true when the username is already present. */
    private boolean availableUsername(String username) {
        return accountRepository.findByUsername(username).isPresent();
    }

    public ResponseEntity<Account> loginUser(Account account) {
        Account accountFromDb = accountRepository.findByUsernameAndPassword(account.getUsername(), account.getPassword());

        if (accountFromDb != null) return ResponseEntity.status(200).body(accountFromDb);

        return ResponseEntity.status(401).build();
    }
}
