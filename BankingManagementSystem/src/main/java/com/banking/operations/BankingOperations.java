package com.banking.operations;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import com.banking.database.DBConnection;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;

public class BankingOperations {

    private static final int MYSQL_DUPLICATE_ENTRY = 1062;
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@email.com"); //make email end it @email.com 
    private static final Pattern PHONE_FORMAT = Pattern.compile("^\\+?[0-9\\s().-]+$");

    public void addCustomer(Customer customer) throws InvalidAccountException, SQLException {
        validate(customer);

        String sql = "INSERT INTO customers (customer_name, email, phone) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, customer.fullName);
            ps.setString(2, customer.email);
            ps.setString(3, customer.PhoneNumber);
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    customer.customerID = keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == MYSQL_DUPLICATE_ENTRY) {
                throw new InvalidAccountException(
                        "A customer with the email " + customer.email + " already exists.", e);
            }
            throw e;
        }
    }

    public List<Customer> loadCustomers() throws SQLException {
        String sql = "SELECT customer_id, customer_name, email, phone FROM customers ORDER BY customer_id";
        List<Customer> customers = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String fullName = rs.getString("customer_name");
                int separator = fullName.indexOf(' ');
                String firstName = separator < 0 ? fullName : fullName.substring(0, separator);
                String surname = separator < 0 ? "" : fullName.substring(separator + 1);

                Customer customer = new Customer(
                        firstName,
                        surname,
                        rs.getString("email"),
                        rs.getString("phone"));
                customer.customerID = rs.getInt("customer_id");
                customers.add(customer);
            }
        }

        return customers;
    }

    public List<Account> loadAccounts(List<Customer> customers) throws SQLException {
        Map<Integer, Customer> customersById = new HashMap<>();
        for (Customer customer : customers) {
            customersById.put(customer.customerID, customer);
        }

        String sql = "SELECT account_number, customer_id, account_type, balance "
                + "FROM accounts ORDER BY account_number";
        List<Account> accounts = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                int customerId = rs.getInt("customer_id");
                Customer customer = customersById.get(customerId);
                if (customer == null) {
                    throw new SQLException("Account references unknown customer ID " + customerId + ".");
                }

                long accountNumber = rs.getLong("account_number");
                double balance = rs.getBigDecimal("balance").doubleValue();
                String accountType = rs.getString("account_type");
                Account account;

                if ("SAVINGS".equalsIgnoreCase(accountType)) {
                    account = new SavingsAccount(customer, accountNumber, balance);
                } else if ("CURRENT".equalsIgnoreCase(accountType)) {
                    account = new CurrentAccount(customer, accountNumber, balance);
                } else {
                    throw new SQLException(
                            "Unsupported account type '" + accountType
                                    + "' for account " + accountNumber + ".");
                }

                accounts.add(account);
            }
        }

        return accounts;
    }

    public void addAccount(Account account) throws SQLException {
        String sql = "INSERT INTO accounts (account_number, customer_id, account_type, balance, created_date) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setLong(1, account.accountNumber);
                    ps.setInt(2, account.customer.customerID);
                    ps.setString(3, account.accountType.name());
                    ps.setBigDecimal(4, toMoney(account.balance));
                    ps.setDate(5, java.sql.Date.valueOf(LocalDate.now()));
                    ps.executeUpdate();
                }
                if (account.balance > 0) {
                    insertTransaction(conn, account.accountNumber, account.customer.fullName,
                            null, account.accountNumber, "DEPOSIT", account.balance, null);
                }
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public boolean deposit(Account account, double amount) throws InvalidAccountException, SQLException {
        double balanceBefore = account.balance;
        if (!account.deposit(amount)) {
            return false;
        }
        try {
            applyBalanceChange(account, amount, "DEPOSIT");
        } catch (SQLException | InvalidAccountException e) {
            account.balance = balanceBefore;
            throw e;
        }
        return true;
    }

    public boolean withdraw(Account account, double amount)
            throws InsufficientBalanceException, InvalidAccountException, SQLException {
        double balanceBefore = account.balance;
        if (!account.withdraw(amount)) {
            return false;
        }
        try {
            applyBalanceChange(account, -amount, "WITHDRAWAL");
        } catch (SQLException | InvalidAccountException e) {
            account.balance = balanceBefore;
            throw e;
        }
        return true;
    }

    public boolean transfer(Account sourceAccount, Account destinationAccount, double amount)
            throws InsufficientBalanceException, InvalidAccountException, SQLException {
        if (sourceAccount == null || destinationAccount == null) {
            throw new InvalidAccountException("Both source and destination accounts are required.");
        }
        if (sourceAccount.accountNumber == destinationAccount.accountNumber) {
            throw new InvalidAccountException("Source and destination accounts must be different.");
        }
        if (!Double.isFinite(amount) || amount <= 0) {
            System.out.println("Transfer amount must be greater than zero.");
            return false;
        }

        double transferAmount = toMoney(amount).doubleValue();
        if (transferAmount <= 0) {
            System.out.println("Transfer amount must be at least one cent.");
            return false;
        }

        double sourceBalanceBefore = sourceAccount.balance;
        double destinationBalanceBefore = destinationAccount.balance;
        String balanceSql = "SELECT account_number, balance FROM accounts "
                + "WHERE account_number IN (?, ?) ORDER BY account_number FOR UPDATE";
        String updateSql = "UPDATE accounts SET balance = ? WHERE account_number = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                Map<Long, BigDecimal> balances = new HashMap<>();
                try (PreparedStatement ps = conn.prepareStatement(balanceSql)) {
                    ps.setLong(1, sourceAccount.accountNumber);
                    ps.setLong(2, destinationAccount.accountNumber);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            balances.put(rs.getLong("account_number"), rs.getBigDecimal("balance"));
                        }
                    }
                }

                BigDecimal sourceBalance = balances.get(sourceAccount.accountNumber);
                BigDecimal destinationBalance = balances.get(destinationAccount.accountNumber);
                if (sourceBalance == null || destinationBalance == null) {
                    throw new InvalidAccountException("The source or destination account does not exist.");
                }

                sourceAccount.balance = sourceBalance.doubleValue();
                destinationAccount.balance = destinationBalance.doubleValue();
                if (!sourceAccount.withdraw(transferAmount)) {
                    sourceAccount.balance = sourceBalanceBefore;
                    destinationAccount.balance = destinationBalanceBefore;
                    conn.rollback();
                    return false;
                }
                if (!destinationAccount.deposit(transferAmount)) {
                    sourceAccount.balance = sourceBalanceBefore;
                    destinationAccount.balance = destinationBalanceBefore;
                    conn.rollback();
                    return false;
                }

                try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                    ps.setBigDecimal(1, toMoney(sourceAccount.balance));
                    ps.setLong(2, sourceAccount.accountNumber);
                    if (ps.executeUpdate() != 1) {
                        throw new InvalidAccountException(
                                "Source account " + sourceAccount.accountNumber + " does not exist.");
                    }

                    ps.setBigDecimal(1, toMoney(destinationAccount.balance));
                    ps.setLong(2, destinationAccount.accountNumber);
                    if (ps.executeUpdate() != 1) {
                        throw new InvalidAccountException(
                                "Destination account " + destinationAccount.accountNumber + " does not exist.");
                    }
                }

                insertTransaction(conn, sourceAccount.accountNumber, sourceAccount.customer.fullName,
                        sourceAccount.accountNumber, destinationAccount.accountNumber,
                        "TRANSFER WITHDRAWAL", transferAmount, null);
                insertTransaction(conn, destinationAccount.accountNumber, destinationAccount.customer.fullName,
                        sourceAccount.accountNumber, destinationAccount.accountNumber,
                        "TRANSFER DEPOSIT", transferAmount, null);
                conn.commit();
                return true;
            } catch (SQLException | InsufficientBalanceException | InvalidAccountException e) {
                sourceAccount.balance = sourceBalanceBefore;
                destinationAccount.balance = destinationBalanceBefore;
                conn.rollback();
                throw e;
            }
        }
    }

    private void applyBalanceChange(Account account, double signedAmount, String type)
            throws InvalidAccountException, SQLException {
        String sql = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                try (PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setBigDecimal(1, toMoney(signedAmount));
                    ps.setLong(2, account.accountNumber);
                    if (ps.executeUpdate() != 1) {
                        throw new InvalidAccountException(
                                "Account " + account.accountNumber + " does not exist in the database.");
                    }
                }
                Long sourceAccountNumber = null;
                Long destinationAccountNumber = null;
                if ("DEPOSIT".equals(type)) {
                    destinationAccountNumber = account.accountNumber;
                } else if ("WITHDRAWAL".equals(type)) {
                    sourceAccountNumber = account.accountNumber;
                } else {
                    throw new SQLException("Unsupported transaction type: " + type);
                }
                insertTransaction(conn, account.accountNumber, account.customer.fullName,
                        sourceAccountNumber, destinationAccountNumber,
                        type, Math.abs(signedAmount), null);
                conn.commit();
            } catch (SQLException | InvalidAccountException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    public List<Transaction> getTransactionHistory(long accountNumber)
            throws InvalidAccountException, SQLException {
        String accountSql = "SELECT 1 FROM accounts WHERE account_number = ?";
        String transactionSql = "SELECT transaction_id, account_number, transaction_type, amount, "
                + "transaction_reference, transaction_date, customer_name, source_account_number, "
                + "destination_account_number FROM transactions "
                + "WHERE account_number = ? OR source_account_number = ? OR destination_account_number = ? "
                + "ORDER BY transaction_date, transaction_id";
        List<Transaction> transactions = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(accountSql)) {
                ps.setLong(1, accountNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new InvalidAccountException(
                                "Account " + accountNumber + " does not exist.");
                    }
                }
            }

            try (PreparedStatement ps = conn.prepareStatement(transactionSql)) {
                ps.setLong(1, accountNumber);
                ps.setLong(2, accountNumber);
                ps.setLong(3, accountNumber);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        long sourceNumber = rs.getLong("source_account_number");
                        Long sourceAccountNumber = rs.wasNull() ? null : sourceNumber;
                        long destinationNumber = rs.getLong("destination_account_number");
                        Long destinationAccountNumber = rs.wasNull() ? null : destinationNumber;

                        transactions.add(new Transaction(
                                rs.getInt("transaction_id"),
                                rs.getLong("account_number"),
                                rs.getString("transaction_type"),
                                rs.getBigDecimal("amount"),
                                rs.getString("transaction_reference"),
                                rs.getTimestamp("transaction_date"),
                                rs.getString("customer_name"),
                                sourceAccountNumber,
                                destinationAccountNumber));
                    }
                }
            }
        }

        return transactions;
    }

    private void insertTransaction(Connection conn, long accountNumber, String customerName,
            Long sourceAccountNumber, Long destinationAccountNumber, String type,
            double amount, String reference) throws SQLException {
        String sql = "INSERT INTO transactions (account_number, customer_name, source_account_number, "
                + "destination_account_number, transaction_type, amount, transaction_reference) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, accountNumber);
            ps.setString(2, customerName);
            if (sourceAccountNumber == null) {
                ps.setNull(3, Types.BIGINT);
            } else {
                ps.setLong(3, sourceAccountNumber);
            }
            if (destinationAccountNumber == null) {
                ps.setNull(4, Types.BIGINT);
            } else {
                ps.setLong(4, destinationAccountNumber);
            }
            ps.setString(5, type);
            ps.setBigDecimal(6, toMoney(amount));
            if (reference == null) {
                ps.setNull(7, Types.VARCHAR);
            } else {
                ps.setString(7, reference);
            }
            ps.executeUpdate();
        }
    }

    private BigDecimal toMoney(double amount) {
        return BigDecimal.valueOf(amount).setScale(2, RoundingMode.HALF_UP);
    }

    private void validate(Customer customer) throws InvalidAccountException {
        if (customer.firstName == null || customer.firstName.trim().isEmpty()
                || customer.surname == null || customer.surname.trim().isEmpty()) {
            throw new InvalidAccountException("First name and surname are required.");
        }
        if (customer.fullName.length() > 100) {
            throw new InvalidAccountException("The full name must be 100 characters or fewer.");
        }
        if (customer.email == null || customer.email.length() > 100
                || !EMAIL_PATTERN.matcher(customer.email).matches()) {
            throw new InvalidAccountException("The email address is not valid.");
        }
        if (customer.PhoneNumber == null || !PHONE_FORMAT.matcher(customer.PhoneNumber).matches()) {
            throw new InvalidAccountException(
                    "The phone number can only contain digits, spaces, dashes, dots, parentheses, and a leading +.");
        }
        String digits = customer.PhoneNumber.replaceAll("[^0-9]", "");
        if (digits.length() < 7 || digits.length() > 15) {
            throw new InvalidAccountException("The phone number must have 7 to 15 digits.");
        }
        customer.PhoneNumber = digits;
    }
}