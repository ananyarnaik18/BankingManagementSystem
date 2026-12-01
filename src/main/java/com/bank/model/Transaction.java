package com.bank.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

/** A single deposit or withdrawal record. */
public class Transaction {
    private long txnId;
    private final long accountNumber;
    private final String type;
    private final BigDecimal amount;
    private final BigDecimal balanceAfter;
    private Timestamp createdAt;

    public Transaction(long accountNumber, String type, BigDecimal amount, BigDecimal balanceAfter) {
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
    }

    public Transaction(long txnId, long accountNumber, String type, BigDecimal amount,
                       BigDecimal balanceAfter, Timestamp createdAt) {
        this(accountNumber, type, amount, balanceAfter);
        this.txnId = txnId;
        this.createdAt = createdAt;
    }

    public long getTxnId() { return txnId; }
    public long getAccountNumber() { return accountNumber; }
    public String getType() { return type; }
    public BigDecimal getAmount() { return amount; }
    public BigDecimal getBalanceAfter() { return balanceAfter; }
    public Timestamp getCreatedAt() { return createdAt; }
}
