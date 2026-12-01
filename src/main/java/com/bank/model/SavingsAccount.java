package com.bank.model;

import java.math.BigDecimal;

/** Savings account: must always keep a minimum balance of Rs. 500. */
public class SavingsAccount extends Account {

    private static final BigDecimal MIN_BALANCE = new BigDecimal("500.00");

    public SavingsAccount(long accountNumber, int customerId, BigDecimal balance, String pinHash) {
        super(accountNumber, customerId, balance, pinHash);
    }

    @Override
    public String getAccountType() {
        return "SAVINGS";
    }

    @Override
    public BigDecimal getMinimumBalance() {
        return MIN_BALANCE;
    }
}
