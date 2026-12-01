package com.bank.service;

import com.bank.dao.AccountDAO;
import com.bank.dao.CustomerDAO;
import com.bank.dao.TransactionDAO;
import com.bank.exception.AccountNotFoundException;
import com.bank.exception.InvalidTransactionException;
import com.bank.model.Account;
import com.bank.model.AccountFactory;
import com.bank.model.Customer;
import com.bank.model.Transaction;
import com.bank.util.DBConnection;
import com.bank.util.PinUtil;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Business layer. Every money-moving operation runs inside ONE database
 * transaction: the balance update and the transaction record either both
 * succeed or both roll back.
 */
public class BankService {

    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");
    private static final Pattern PHONE = Pattern.compile("^\\d{10}$");

    private final CustomerDAO customerDAO = new CustomerDAO();
    private final AccountDAO accountDAO = new AccountDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    /** Creates a customer and an account; returns the new account number. */
    public long openAccount(Customer customer, String accountType, BigDecimal initialDeposit, String pin)
            throws SQLException {
        validateCustomer(customer);
        if (!PinUtil.isValid(pin)) {
            throw new InvalidTransactionException("PIN must be exactly 4 digits.");
        }
        BigDecimal initial = scale(initialDeposit);
        if (initial.signum() < 0) {
            throw new InvalidTransactionException("Initial deposit cannot be negative.");
        }

        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                int customerId = customerDAO.insert(con, customer);
                Account account = AccountFactory.create(accountType, 0, customerId, initial, PinUtil.hash(pin));
                if (initial.compareTo(account.getMinimumBalance()) < 0) {
                    throw new InvalidTransactionException(
                            "A " + account.getAccountType() + " account needs an opening balance of at least Rs. "
                                    + account.getMinimumBalance().toPlainString());
                }
                long accountNumber = accountDAO.insert(con, account);
                if (initial.signum() > 0) {
                    transactionDAO.insert(con, new Transaction(accountNumber, "DEPOSIT", initial, initial));
                }
                con.commit();
                return accountNumber;
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    /** Deposit does not need a PIN. Returns the new balance. */
    public BigDecimal deposit(long accountNumber, BigDecimal amount) throws SQLException {
        return applyTransaction(accountNumber, scale(amount), null, true);
    }

    /** Withdrawal requires the account PIN. Returns the new balance. */
    public BigDecimal withdraw(long accountNumber, BigDecimal amount, String pin) throws SQLException {
        return applyTransaction(accountNumber, scale(amount), pin, false);
    }

    /** Balance inquiry (PIN protected). */
    public Account getAccount(long accountNumber, String pin) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            return loadAndVerify(con, accountNumber, pin, false);
        }
    }

    public Customer getCustomer(int customerId) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            return customerDAO.findById(con, customerId);
        }
    }

    /** Last N transactions (PIN protected). */
    public List<Transaction> getMiniStatement(long accountNumber, String pin, int count) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            loadAndVerify(con, accountNumber, pin, false);
            return transactionDAO.findRecent(con, accountNumber, count);
        }
    }

    // ---------- internals ----------

    private BigDecimal applyTransaction(long accountNumber, BigDecimal amount, String pin, boolean isDeposit)
            throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                Account account;
                if (isDeposit) {
                    account = accountDAO.findByNumber(con, accountNumber, true);
                    if (account == null) {
                        throw new AccountNotFoundException(accountNumber);
                    }
                    account.deposit(amount);
                } else {
                    account = loadAndVerify(con, accountNumber, pin, true);
                    account.withdraw(amount);
                }
                accountDAO.updateBalance(con, accountNumber, account.getBalance());
                transactionDAO.insert(con, new Transaction(
                        accountNumber, isDeposit ? "DEPOSIT" : "WITHDRAWAL", amount, account.getBalance()));
                con.commit();
                return account.getBalance();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        }
    }

    private Account loadAndVerify(Connection con, long accountNumber, String pin, boolean lockRow)
            throws SQLException {
        Account account = accountDAO.findByNumber(con, accountNumber, lockRow);
        if (account == null) {
            throw new AccountNotFoundException(accountNumber);
        }
        if (!account.verifyPin(pin)) {
            throw new InvalidTransactionException("Incorrect PIN.");
        }
        return account;
    }

    private BigDecimal scale(BigDecimal amount) {
        if (amount == null) {
            throw new InvalidTransactionException("Amount is required.");
        }
        return amount.setScale(2, RoundingMode.HALF_UP);
    }

    private void validateCustomer(Customer c) {
        if (c.getName() == null || c.getName().isBlank()) {
            throw new InvalidTransactionException("Name cannot be empty.");
        }
        if (c.getEmail() == null || !EMAIL.matcher(c.getEmail()).matches()) {
            throw new InvalidTransactionException("Invalid email format.");
        }
        if (c.getPhone() == null || !PHONE.matcher(c.getPhone()).matches()) {
            throw new InvalidTransactionException("Phone must be exactly 10 digits.");
        }
    }
}
