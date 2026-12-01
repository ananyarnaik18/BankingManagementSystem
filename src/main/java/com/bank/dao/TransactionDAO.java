package com.bank.dao;

import com.bank.model.Transaction;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** JDBC operations for the transactions table. */
public class TransactionDAO {

    public void insert(Connection con, Transaction t) throws SQLException {
        String sql = "INSERT INTO transactions (account_number, txn_type, amount, balance_after) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, t.getAccountNumber());
            ps.setString(2, t.getType());
            ps.setBigDecimal(3, t.getAmount());
            ps.setBigDecimal(4, t.getBalanceAfter());
            ps.executeUpdate();
        }
    }

    public List<Transaction> findRecent(Connection con, long accountNumber, int limit) throws SQLException {
        String sql = "SELECT * FROM transactions WHERE account_number = ? ORDER BY txn_id DESC LIMIT ?";
        List<Transaction> list = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            ps.setInt(2, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Transaction(
                            rs.getLong("txn_id"),
                            rs.getLong("account_number"),
                            rs.getString("txn_type"),
                            rs.getBigDecimal("amount"),
                            rs.getBigDecimal("balance_after"),
                            rs.getTimestamp("created_at")));
                }
            }
        }
        return list;
    }
}
