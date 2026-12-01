package com.bank.exception;

/** Base class for all business-rule violations in the banking app. */
public class BankException extends RuntimeException {
    public BankException(String message) {
        super(message);
    }
}
