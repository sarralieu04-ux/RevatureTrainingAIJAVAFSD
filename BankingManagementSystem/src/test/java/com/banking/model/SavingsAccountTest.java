package com.banking.model;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.banking.exception.InsufficientBalanceException;

class SavingsAccountTest {

    private SavingsAccount account;

    @BeforeEach
    void setUp() {
        Customer customer = new Customer("Ada", "Lovelace", "adalovelace@email.com", "555-123-4567");
        customer.customerID = 1000;
        account = new SavingsAccount(customer, 1_000_000_001L, 500.00);
    }

    @Test
    void depositIncreasesBalance() {
        assertTrue(account.deposit(50.0));
        assertEquals(550.0, account.getAccountBalance(), 0.001);
    }

    @Test
    void depositRejectsZeroAndNegativeAmounts() {
        assertFalse(account.deposit(0));
        assertFalse(account.deposit(-10));
        assertEquals(500.0, account.getAccountBalance(), 0.001);
    }

    @Test
    void withdrawLeavingExactlyTheMinimumSucceeds() throws InsufficientBalanceException {
        assertTrue(account.withdraw(400.0));
        assertEquals(100.0, account.getAccountBalance(), 0.001);
    }

    @Test
    void withdrawBelowMinimumThrowsAndKeepsBalance() {
        assertThrows(InsufficientBalanceException.class, () -> account.withdraw(450.0));
        assertEquals(500.0, account.getAccountBalance(), 0.001);
    }

    @Test
    void insufficientBalanceMessageExplainsTheShortfall() {
        InsufficientBalanceException ex =
                assertThrows(InsufficientBalanceException.class, () -> account.withdraw(450.0));
        assertTrue(ex.getMessage().contains("minimum balance"));
    }

    @Test
    void openingDepositBelowMinimumIsRejected() {
        assertThrows(InsufficientBalanceException.class,
                () -> SavingsAccount.validateOpeningDeposit(99.99));
    }

    @Test
    void openingDepositAtMinimumIsAccepted() {
        assertDoesNotThrow(() -> SavingsAccount.validateOpeningDeposit(100.0));
    }
}