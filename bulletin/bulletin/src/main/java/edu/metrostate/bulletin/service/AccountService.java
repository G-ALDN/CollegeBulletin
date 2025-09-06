package edu.metrostate.bulletin.service;

import edu.metrostate.bulletin.model.Account;
import edu.metrostate.bulletin.model.Admin;
import edu.metrostate.bulletin.model.ContentCreator;
import edu.metrostate.bulletin.model.User;
import edu.metrostate.bulletin.repo.AccountRepo;
import jakarta.transaction.Transactional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class AccountService {
    @Autowired
    private AccountRepo accountRepo;
    private PasswordEncoder passwordEncoder;

    public AccountService(AccountRepo accountRepo, PasswordEncoder passwordEncoder) {
        this.accountRepo = accountRepo;
        this.passwordEncoder = passwordEncoder;
    }

    /*
     * Create
     * Retrieve
     * Update
     * Delete
     */

    public Account getAccount(String accountid) {
        return accountRepo.findById(accountid).orElse(null);
    }

    public List<Account> getAllAccounts() {
        return accountRepo.findAll();
    }

    @Transactional // Ensures transaction commits automatically
    public Account addAccount(Account account) {
        // Add validation and password hashing here
        // Validate required fields

        if (account.getEmail() == null || account.getPassword() == null) {
            throw new IllegalArgumentException("Email and password are required");
        }
        // Check if email already exists
        if (accountRepo.findByEmail(account.getEmail()).isPresent()) {
            throw new IllegalArgumentException("Email already in use");
        }
        account.setPassword(passwordEncoder.encode(account.getPassword()));

        System.out.println("From Account service addAccount");
        System.out.println(account);

        return accountRepo.save(account);
    }

    public void deleteAccount(String accountid) {
        accountRepo.deleteById(accountid);
    }

    public Account updateAccount(Account account) {
        return accountRepo.save(account);
    }

    public List<Account> getAllAdmins() {
        ArrayList<Account> res = new ArrayList<>();
        for (Account account : accountRepo.findAll()) {
            if (account instanceof Admin) {
                res.add(account);
            }
        }
        return res;
    }

    public List<Account> getAllContentCreators() {
        ArrayList<Account> res = new ArrayList<>();
        for (Account account : accountRepo.findAll()) {
            if (account instanceof ContentCreator) {
                res.add(account);
            }
        }
        return res;
    }

    public List<Account> getAllUsers() {
        ArrayList<Account> res = new ArrayList<>();
        for (Account account : accountRepo.findAll()) {
            if (account instanceof User) {
                res.add(account);
            }
        }
        return res;
    }
    public boolean isEmailTaken(String email, String accountId) {
        Optional<Account> existingAccount = accountRepo.findByEmail(email);
        return existingAccount.isPresent() && !existingAccount.get().getAccountId().equals(accountId);
    }
}
