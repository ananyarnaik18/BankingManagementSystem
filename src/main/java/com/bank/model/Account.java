package com.bank.model;

import com.bank.exception.InsufficientFundsException;
import com.bank.exception.InvalidTransactionException;
import com.bank.util.PinUtil;

import java.math.BigDecimal;

/**
 * Abstract base class for all account types.
 * Demonstrates ENCAPSULATION (private state, controlled mutation) and
 * INHERITANCE / POLYMORPHISM (subclasses define their own minimum balance).
 */
public abstract class Account {

    private final long accountNumber;
    private final int customerId;
    private final String pinHash;
    private BigDecimal balance;

    protected Account(long accountNumber, int customerId, BigDecimal balance, String pinHash) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.balance = balance;
        this.pinHash = pinHash;
    }

    /** Account type name stored in the database, e.g. SAVINGS. */
    public abstract String getAccountType();

    /** Lowest balance allowed after a withdrawal (negative = overdraft limit). */
    public abstract BigDecimal getMinimumBalance();

    public void deposit(BigDecimal amount) {
        validateAmount(amount);
        balance = balance.add(amount);
    }

    public void withdraw(BigDecimal amount) {
        validateAmount(amount);
        BigDecimal newBalance = balance.subtract(amount);
        if (newBalance.compareTo(getMinimumBalance()) < 0) {
            throw new InsufficientFundsException(
                    "Insufficient funds. Minimum balance for a " + getAccountType()
                            + " account is Rs. " + getMinimumBalance().toPlainString());
        }
        balance = newBalance;
    }

    public boolean verifyPin(String rawPin) {
        return rawPin != null && pinHash.equals(PinUtil.hash(rawPin));
    }

    private void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidTransactionException("Amount must be greater than zero.");
        }
    }

    public long getAccountNumber() { return accountNumber; }
    public int getCustomerId() { return customerId; }
    public String getPinHash() { return pinHash; }
    public BigDecimal getBalance() { return balance; }
}
