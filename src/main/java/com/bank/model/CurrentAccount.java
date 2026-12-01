package com.bank.model;

import java.math.BigDecimal;

/** Current account: no minimum balance, but allows an overdraft up to Rs. 10,000. */
public class CurrentAccount extends Account {

    private static final BigDecimal OVERDRAFT_LIMIT = new BigDecimal("-10000.00");

    public CurrentAccount(long accountNumber, int customerId, BigDecimal balance, String pinHash) {
        super(accountNumber, customerId, balance, pinHash);
    }

    @Override
    public String getAccountType() {
        return "CURRENT";
    }

    @Override
    public BigDecimal getMinimumBalance() {
        return OVERDRAFT_LIMIT;
    }
}
