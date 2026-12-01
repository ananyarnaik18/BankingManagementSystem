package com.bank.model;

import java.math.BigDecimal;

/** Creates the correct Account subclass from its type name. */
public final class AccountFactory {

    private AccountFactory() { }

    public static Account create(String type, long accountNumber, int customerId,
                                 BigDecimal balance, String pinHash) {
        if ("SAVINGS".equalsIgnoreCase(type)) {
            return new SavingsAccount(accountNumber, customerId, balance, pinHash);
        }
        if ("CURRENT".equalsIgnoreCase(type)) {
            return new CurrentAccount(accountNumber, customerId, balance, pinHash);
        }
        throw new IllegalArgumentException("Unknown account type: " + type);
    }
}
