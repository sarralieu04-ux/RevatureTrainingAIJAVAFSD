package com.banking;

public interface BankOperations {
    boolean deposit(double amount);

    boolean withdraw(double amount);

    double getAccountBalance();

    void viewDetails();
}