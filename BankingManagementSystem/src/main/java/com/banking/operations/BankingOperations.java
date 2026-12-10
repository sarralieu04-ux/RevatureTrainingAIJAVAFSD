package com.banking.operations;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.regex.Pattern;

import com.banking.database.DBConnection;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Customer;

public class BankingOperations {

    private static final int MYSQL_DUPLICATE_ENTRY = 1062;
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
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
