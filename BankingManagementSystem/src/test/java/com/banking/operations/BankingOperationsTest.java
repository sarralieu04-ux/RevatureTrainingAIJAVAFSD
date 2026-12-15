package com.banking.operations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.banking.database.DBConnection;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class BankingOperationsTest {

    private static final long SOURCE_NUMBER = 1_000_000_001L;
    private static final long DESTINATION_NUMBER = 1_000_000_002L;

    @Mock
    private Connection connection;

    @Mock
    private PreparedStatement statement;

    @Mock
    private ResultSet resultSet;

    private MockedStatic<DBConnection> dbConnection;
    private BankingOperations operations;

    @BeforeEach
    void setUp() throws SQLException {
        // Every DBConnection.getConnection() call now returns our fake connection,
        // so no real MySQL server is ever contacted.
        dbConnection = Mockito.mockStatic(DBConnection.class);
        dbConnection.when(DBConnection::getConnection).thenReturn(connection);
        when(connection.prepareStatement(anyString())).thenReturn(statement);
        when(connection.prepareStatement(anyString(), anyInt())).thenReturn(statement);
        operations = new BankingOperations();
    }

    @AfterEach
    void tearDown() {
        dbConnection.close();
    }

    // ---------- helpers ----------

    private Customer newCustomer() {
        Customer customer = new Customer("Ada", "Lovelace", "ada@example.com", "5551234567");
        customer.customerID = 1000;
        return customer;
    }

    private SavingsAccount savingsAccount(long accountNumber, double balance) {
        return new SavingsAccount(newCustomer(), accountNumber, balance);
    }

    // Makes the "SELECT ... FOR UPDATE" in transfer() return two rows:
    // the source account first, then the destination account.
    private void stubBalanceQuery(String sourceBalance, String destinationBalance) throws SQLException {
        when(statement.executeQuery()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true, true, false);
        when(resultSet.getLong("account_number")).thenReturn(SOURCE_NUMBER, DESTINATION_NUMBER);
        when(resultSet.getBigDecimal("balance"))
                .thenReturn(new BigDecimal(sourceBalance), new BigDecimal(destinationBalance));
    }

    // ---------- addCustomer ----------

    @Test
    void addCustomerRejectsInvalidEmailWithoutTouchingTheDatabase() {
        Customer customer = new Customer("Ada", "Lovelace", "not-an-email", "5551234567");

        InvalidAccountException ex =
                assertThrows(InvalidAccountException.class, () -> operations.addCustomer(customer));

        assertTrue(ex.getMessage().contains("email"));
        dbConnection.verify(DBConnection::getConnection, never());
    }

    @Test
    void addCustomerCleansPhoneNumberAndStoresGeneratedId() throws Exception {
        Customer customer = new Customer("Ada", "Lovelace", "ada@example.com", "(282) 472-1032");
        when(statement.getGeneratedKeys()).thenReturn(resultSet);
        when(resultSet.next()).thenReturn(true);
        when(resultSet.getInt(1)).thenReturn(1000);

        operations.addCustomer(customer);

        assertEquals(1000, customer.customerID);
        assertEquals("2824721032", customer.PhoneNumber);
        verify(statement).setString(1, "Ada Lovelace");
        verify(statement).setString(2, "ada@example.com");
        verify(statement).setString(3, "2824721032");
        verify(statement).executeUpdate();
    }

    @Test
    void addCustomerTurnsDuplicateEmailIntoInvalidAccountException() throws Exception {
        Customer customer = newCustomer();
        // 1062 is MySQL's "duplicate entry" error code
        when(statement.executeUpdate()).thenThrow(new SQLException("Duplicate entry", "23000", 1062));

        InvalidAccountException ex =
                assertThrows(InvalidAccountException.class, () -> operations.addCustomer(customer));

        assertTrue(ex.getMessage().contains("already exists"));
    }

    // ---------- deposit / withdraw ----------

    @Test
    void depositUpdatesBalanceAndCommitsOnce() throws Exception {
        SavingsAccount account = savingsAccount(SOURCE_NUMBER, 500.0);
        when(statement.executeUpdate()).thenReturn(1);

        assertTrue(operations.deposit(account, 50.0));

        assertEquals(550.0, account.getAccountBalance(), 0.001);
        verify(connection).setAutoCommit(false);
        verify(connection).commit();
        verify(connection, never()).rollback();
    }

    @Test
    void failedDepositRestoresBalanceAndRollsBack() throws Exception {
        SavingsAccount account = savingsAccount(SOURCE_NUMBER, 500.0);
        when(statement.executeUpdate()).thenThrow(new SQLException("db down"));

        assertThrows(SQLException.class, () -> operations.deposit(account, 50.0));

        assertEquals(500.0, account.getAccountBalance(), 0.001);
        verify(connection).rollback();
        verify(connection, never()).commit();
    }

    @Test
    void withdrawBelowMinimumNeverReachesTheDatabase() {
        SavingsAccount account = savingsAccount(SOURCE_NUMBER, 150.0);

        assertThrows(InsufficientBalanceException.class, () -> operations.withdraw(account, 100.0));

        assertEquals(150.0, account.getAccountBalance(), 0.001);
        dbConnection.verify(DBConnection::getConnection, never());
    }

    // ---------- transfer ----------

    @Test
    void transferMovesMoneyAndCommitsBothUpdatesTogether() throws Exception {
        SavingsAccount source = savingsAccount(SOURCE_NUMBER, 500.0);
        SavingsAccount destination = savingsAccount(DESTINATION_NUMBER, 200.0);
        stubBalanceQuery("500.00", "200.00");
        when(statement.executeUpdate()).thenReturn(1);

        assertTrue(operations.transfer(source, destination, 100.0));

        assertEquals(400.0, source.getAccountBalance(), 0.001);
        assertEquals(300.0, destination.getAccountBalance(), 0.001);
        verify(statement).setBigDecimal(1, new BigDecimal("400.00"));
        verify(statement).setBigDecimal(1, new BigDecimal("300.00"));
        verify(connection).commit();
        verify(connection, never()).rollback();
    }

    @Test
    void transferRollsBackAndRestoresBalancesWhenAnUpdateFails() throws Exception {
        SavingsAccount source = savingsAccount(SOURCE_NUMBER, 500.0);
        SavingsAccount destination = savingsAccount(DESTINATION_NUMBER, 200.0);
        stubBalanceQuery("500.00", "200.00");
        when(statement.executeUpdate()).thenThrow(new SQLException("db down"));

        assertThrows(SQLException.class, () -> operations.transfer(source, destination, 100.0));

        assertEquals(500.0, source.getAccountBalance(), 0.001);
        assertEquals(200.0, destination.getAccountBalance(), 0.001);
        verify(connection).rollback();
        verify(connection, never()).commit();
    }

    @Test
    void transferWithInsufficientFundsRollsBackWithoutWritingAnything() throws Exception {
        SavingsAccount source = savingsAccount(SOURCE_NUMBER, 150.0);
        SavingsAccount destination = savingsAccount(DESTINATION_NUMBER, 200.0);
        stubBalanceQuery("150.00", "200.00");

        assertThrows(InsufficientBalanceException.class,
                () -> operations.transfer(source, destination, 100.0));

        assertEquals(150.0, source.getAccountBalance(), 0.001);
        assertEquals(200.0, destination.getAccountBalance(), 0.001);
        verify(connection).rollback();
        verify(connection, never()).commit();
        verify(statement, never()).executeUpdate();
    }

    @Test
    void transferToTheSameAccountIsRejectedBeforeAnyDatabaseWork() {
        SavingsAccount account = savingsAccount(SOURCE_NUMBER, 500.0);

        assertThrows(InvalidAccountException.class, () -> operations.transfer(account, account, 10.0));

        dbConnection.verify(DBConnection::getConnection, never());
    }
}