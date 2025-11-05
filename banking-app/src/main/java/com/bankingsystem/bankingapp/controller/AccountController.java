package com.bankingsystem.bankingapp.controller;

import com.bankingsystem.bankingapp.model.Account;
import com.bankingsystem.bankingapp.service.AccountService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// Marks this class as a REST controller
@RestController
// Base path for all account-related endpoints
@RequestMapping("/api/accounts")

public class AccountController {
    private final AccountService accountService;

    // Constructor injection for AccountService (Spring will provide the bean)
    public AccountController(AccountService accountService) {
        this.accountService = accountService;
    }

    // -------------------------
    // 1. Get Account Details
    // Example: GET /api/accounts/1234567890
    // -------------------------
    @GetMapping("/{accountNumber}")
    public Account getAccount(@PathVariable String accountNumber) {
        return accountService.getAccountByNumber(accountNumber);
    }

    // -------------------------
    // 2. Deposit Money
    // Example: POST /api/accounts/1234567890/deposit?amount=500
    // -------------------------
    @PostMapping("/{accountNumber}/deposit")
    public boolean deposit(@PathVariable String accountNumber,
                           @RequestParam double amount) {
        return accountService.deposit(accountNumber, amount);
    }

    // -------------------------
    // 3. Withdraw Money
    // Example: POST /api/accounts/1234567890/withdraw?amount=200
    // -------------------------
    @PostMapping("/{accountNumber}/withdraw")
    public boolean withdraw(@PathVariable String accountNumber,
                            @RequestParam double amount) {
        return accountService.withdraw(accountNumber, amount);
    }

    // -------------------------
    // 4. Transaction History
    // Example: GET /api/accounts/1234567890/transactions
    // -------------------------
    @GetMapping("/{accountNumber}/transactions")
    public List<String> transactionHistory(@PathVariable String accountNumber) {
        return accountService.getTransactionHistory(accountNumber);
    }
}
