package com.bank.dao;

import com.bank.model.Account;
import com.bank.model.AccountFactory;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/** JDBC operations for the accounts table. */
public class AccountDAO {

    public long insert(Connection con, Account account) throws SQLException {
        String sql = "INSERT INTO accounts (customer_id, account_type, balance, pin_hash) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, account.getCustomerId());
            ps.setString(2, account.getAccountType());
            ps.setBigDecimal(3, account.getBalance());
            ps.setString(4, account.getPinHash());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new SQLException("Account insert failed, no account number returned.");
            }
        }
    }

    /**
     * Finds an account. When lockRow is true, uses SELECT ... FOR UPDATE so that
     * two simultaneous transactions cannot corrupt the balance.
     */
    public Account findByNumber(Connection con, long accountNumber, boolean lockRow) throws SQLException {
        String sql = "SELECT * FROM accounts WHERE account_number = ?" + (lockRow ? " FOR UPDATE" : "");
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return AccountFactory.create(
                            rs.getString("account_type"),
                            rs.getLong("account_number"),
                            rs.getInt("customer_id"),
                            rs.getBigDecimal("balance"),
                            rs.getString("pin_hash"));
                }
                return null;
            }
        }
    }

    public void updateBalance(Connection con, long accountNumber, BigDecimal newBalance) throws SQLException {
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBigDecimal(1, newBalance);
            ps.setLong(2, accountNumber);
            ps.executeUpdate();
        }
    }
}
