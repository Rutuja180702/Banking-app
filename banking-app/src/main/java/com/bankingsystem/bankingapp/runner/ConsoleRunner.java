package com.bankingsystem.bankingapp.runner;

import com.bankingsystem.bankingapp.model.Account;
import com.bankingsystem.bankingapp.service.AccountService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Scanner;

//@Component

public class ConsoleRunner implements CommandLineRunner{
    private final AccountService accountService;

    public ConsoleRunner(AccountService accountService) {
        this.accountService = accountService;
    }

    @Override
    public void run(String... args) throws Exception {
        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter Account Number: ");
        String accountNumber = scanner.nextLine();

        System.out.print("Enter PIN: ");
        String pin = scanner.nextLine();

        if (!accountService.authenticate(accountNumber, pin)) {
            System.out.println("❌ Invalid login credentials!");
            return;
        }

        Account account = accountService.getAccountByNumber(accountNumber);
        displayAccountDetails(account);

        boolean running = true;
        while (running) {
            System.out.println("\n1. Deposit");
            System.out.println("2. Withdraw");
            System.out.println("3. Transaction History");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");
            int choice = scanner.nextInt();

            switch (choice) {
                case 1 -> {
                    System.out.print("Enter deposit amount: ");
                    double amount = scanner.nextDouble();
                    if (accountService.deposit(accountNumber, amount)) {
                        System.out.println("✅ INR " + amount + " deposited successfully.");
                    } else {
                        System.out.println("❌ Invalid deposit amount!");
                    }
                    account = accountService.getAccountByNumber(accountNumber);
                    displayAccountDetails(account);
                }
                case 2 -> {
                    System.out.print("Enter withdrawal amount: ");
                    double amount = scanner.nextDouble();
                    if (accountService.withdraw(accountNumber, amount)) {
                        System.out.println("✅ INR " + amount + " withdrawn successfully.");
                    } else {
                        System.out.println("❌ Insufficient funds or invalid amount!");
                    }
                    account = accountService.getAccountByNumber(accountNumber);
                    displayAccountDetails(account);
                }
                case 3 -> {
                    List<String> history = accountService.getTransactionHistory(accountNumber);
                    System.out.println("\n📜 Transaction History:");
                    if (history.isEmpty()) {
                        System.out.println("No transactions found.");
                    } else {
                        history.forEach(System.out::println);
                    }
                }
                case 4 -> {
                    System.out.println("✅ Exiting...");
                    running = false;
                }
                default -> System.out.println("❌ Invalid choice. Try again.");
            }
        }

        scanner.close();
    }

    private void displayAccountDetails(Account account) {
        System.out.println("\nAccount Details:");
        System.out.println("Account Number: " + account.getAccountNumber());
        System.out.println("Account Holder: " + account.getAccountHolder());
        System.out.println("Current Balance: INR " + account.getBalance());
    }

}
