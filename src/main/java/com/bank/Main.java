package com.bank;

import com.bank.exception.BankException;
import com.bank.model.Account;
import com.bank.model.Customer;
import com.bank.model.Transaction;
import com.bank.service.BankService;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/** Console UI for the Banking Management System. */
public class Main {

    private static final Scanner SC = new Scanner(System.in);
    private static final BankService BANK = new BankService();

    public static void main(String[] args) {
        System.out.println("====================================");
        System.out.println("      BANKING MANAGEMENT SYSTEM");
        System.out.println("====================================");

        boolean running = true;
        while (running) {
            printMenu();
            int choice = (int) readLong("Enter your choice: ");
            try {
                switch (choice) {
                    case 1 -> openAccount();
                    case 2 -> deposit();
                    case 3 -> withdraw();
                    case 4 -> balanceInquiry();
                    case 5 -> miniStatement();
                    case 0 -> {
                        System.out.println("Thank you for banking with us!");
                        running = false;
                    }
                    default -> System.out.println("Invalid choice. Try again.");
                }
            } catch (BankException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (SQLException e) {
                if (e.getErrorCode() == 1062) {
                    System.out.println("Error: a customer with that email already exists.");
                } else {
                    System.out.println("Database error: " + e.getMessage());
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n1. Open New Account");
        System.out.println("2. Deposit");
        System.out.println("3. Withdraw");
        System.out.println("4. Balance Inquiry");
        System.out.println("5. Mini Statement (last 5 transactions)");
        System.out.println("0. Exit");
    }

    private static void openAccount() throws SQLException {
        System.out.println("\n--- Open New Account ---");
        System.out.print("Full name: ");
        String name = SC.nextLine().trim();
        System.out.print("Email: ");
        String email = SC.nextLine().trim();
        System.out.print("Phone (10 digits): ");
        String phone = SC.nextLine().trim();
        System.out.print("Address: ");
        String address = SC.nextLine().trim();
        int type = (int) readLong("Account type (1 = Savings, 2 = Current): ");
        String accountType = (type == 2) ? "CURRENT" : "SAVINGS";
        BigDecimal initial = readAmount("Initial deposit (Rs.): ");
        System.out.print("Set a 4-digit PIN: ");
        String pin = SC.nextLine().trim();

        long accNo = BANK.openAccount(new Customer(name, email, phone, address), accountType, initial, pin);
        System.out.println("Account created successfully! Your account number is: " + accNo);
    }

    private static void deposit() throws SQLException {
        long accNo = readLong("Account number: ");
        BigDecimal amount = readAmount("Amount to deposit (Rs.): ");
        BigDecimal balance = BANK.deposit(accNo, amount);
        System.out.println("Deposit successful. New balance: Rs. " + format(balance));
    }

    private static void withdraw() throws SQLException {
        long accNo = readLong("Account number: ");
        System.out.print("PIN: ");
        String pin = SC.nextLine().trim();
        BigDecimal amount = readAmount("Amount to withdraw (Rs.): ");
        BigDecimal balance = BANK.withdraw(accNo, amount, pin);
        System.out.println("Withdrawal successful. New balance: Rs. " + format(balance));
    }

    private static void balanceInquiry() throws SQLException {
        long accNo = readLong("Account number: ");
        System.out.print("PIN: ");
        String pin = SC.nextLine().trim();
        Account account = BANK.getAccount(accNo, pin);
        Customer customer = BANK.getCustomer(account.getCustomerId());
        System.out.println("\nAccount Holder : " + (customer == null ? "-" : customer.getName()));
        System.out.println("Account Number : " + account.getAccountNumber());
        System.out.println("Account Type   : " + account.getAccountType());
        System.out.println("Balance        : Rs. " + format(account.getBalance()));
    }

    private static void miniStatement() throws SQLException {
        long accNo = readLong("Account number: ");
        System.out.print("PIN: ");
        String pin = SC.nextLine().trim();
        List<Transaction> list = BANK.getMiniStatement(accNo, pin, 5);
        if (list.isEmpty()) {
            System.out.println("No transactions yet.");
            return;
        }
        String line = "+--------+------------+--------------+--------------+---------------------+";
        System.out.println(line);
        System.out.println(String.format("| %-6s | %-10s | %-12s | %-12s | %-19s |",
                "Txn ID", "Type", "Amount", "Balance", "Date/Time"));
        System.out.println(line);
        for (Transaction t : list) {
            System.out.println(String.format("| %-6d | %-10s | %12s | %12s | %-19s |",
                    t.getTxnId(), t.getType(), format(t.getAmount()), format(t.getBalanceAfter()),
                    String.valueOf(t.getCreatedAt()).substring(0, 19)));
        }
        System.out.println(line);
    }

    // ---------- helpers ----------

    private static long readLong(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Long.parseLong(SC.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    private static BigDecimal readAmount(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return new BigDecimal(SC.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid amount.");
            }
        }
    }

    private static String format(BigDecimal value) {
        return String.format("%,.2f", value);
    }
}
