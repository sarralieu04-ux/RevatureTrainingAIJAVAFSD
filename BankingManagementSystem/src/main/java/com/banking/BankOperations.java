package com.banking;

import com.banking.exception.InsufficientBalanceException;

public interface BankOperations {
    boolean deposit(double amount);

    boolean withdraw(double amount) throws InsufficientBalanceException;

    double getAccountBalance();

    void viewDetails();
}
