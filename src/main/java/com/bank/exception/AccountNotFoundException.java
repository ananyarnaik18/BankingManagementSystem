package com.bank.exception;

public class AccountNotFoundException extends BankException {
    public AccountNotFoundException(long accountNumber) {
        super("Account " + accountNumber + " not found.");
    }
}
