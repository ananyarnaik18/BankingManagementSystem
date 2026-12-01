package com.bank.exception;

/** Thrown for invalid amounts, wrong PIN, or bad input. */
public class InvalidTransactionException extends BankException {
    public InvalidTransactionException(String message) {
        super(message);
    }
}
