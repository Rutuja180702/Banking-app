package com.bankingsystem.bankingapp.service;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Service;
import com.bankingsystem.bankingapp.model.Account;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Service
public class AccountService {
    private final JdbcTemplate jdbcTemplate;

    public AccountService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // 🔹 Fetch account details by account number
    public Account getAccountByNumber(String accountNumber) {
        String sql = "SELECT * FROM accounts WHERE account_number = ?";
        List<Account> accounts = jdbcTemplate.query(sql, new Object[]{accountNumber}, new AccountRowMapper());
        if (accounts.isEmpty()) {
            return null;
        }
        return accounts.get(0);
    }

    // 🔹 Deposit amount
    public boolean deposit(String accountNumber, double amount) {
        if (amount <= 0) return false;

        String sql = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";
        int rows = jdbcTemplate.update(sql, amount, accountNumber);

        if (rows > 0) {
            recordTransaction(accountNumber, "Deposit", amount);
            return true;
        }
        return false;
    }

    // 🔹 Withdraw amount
    public boolean withdraw(String accountNumber, double amount) {
        Account account = getAccountByNumber(accountNumber);
        if (account == null || amount <= 0 || amount > account.getBalance()) return false;

        String sql = "UPDATE accounts SET balance = balance - ? WHERE account_number = ?";
        int rows = jdbcTemplate.update(sql, amount, accountNumber);

        if (rows > 0) {
            recordTransaction(accountNumber, "Withdrawal", amount);
            return true;
        }
        return false;
    }

    // 🔹 Record transaction
    private void recordTransaction(String accountNumber, String type, double amount) {
        String sql = "INSERT INTO transactions (account_number, type, amount) VALUES (?, ?, ?)";
        jdbcTemplate.update(sql, accountNumber, type, amount);
    }

    // 🔹 Get transaction history
    public List<String> getTransactionHistory(String accountNumber) {
        String sql = "SELECT * FROM transactions WHERE account_number = ? ORDER BY transaction_date DESC";
        return jdbcTemplate.query(sql, new Object[]{accountNumber}, (rs, rowNum) ->
                rs.getTimestamp("transaction_date") + " | " +
                        rs.getString("type").toUpperCase() + " | INR " +
                        rs.getDouble("amount")
        );
    }

    // 🔹 Authenticate
    public boolean authenticate(String accountNumber, String pin) {
        String sql = "SELECT * FROM accounts WHERE account_number = ? AND pin = ?";
        List<Account> accounts = jdbcTemplate.query(sql, new Object[]{accountNumber, pin}, new AccountRowMapper());
        return !accounts.isEmpty();
    }

    // 🔹 RowMapper for Account
    private static class AccountRowMapper implements RowMapper<Account> {
        @Override
        public Account mapRow(ResultSet rs, int rowNum) throws SQLException {
            Account account = new Account();
            account.setAccountNumber(rs.getString("account_number"));
            account.setAccountHolder(rs.getString("name"));
            account.setBalance(rs.getDouble("balance"));
            return account;
        }
    }
}
