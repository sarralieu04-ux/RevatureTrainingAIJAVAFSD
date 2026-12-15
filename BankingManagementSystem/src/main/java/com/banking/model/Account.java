package com.banking.model;
import com.banking.exception.InsufficientBalanceException;
import com.banking.BankOperations;

public abstract class Account implements BankOperations {
    public enum Type {
        SAVINGS,
        CURRENT
    }

    private static long nextAccountNumber = 1_000_000_000L;

    public long accountNumber;
    public Customer customer;
    public Type accountType;
    public double balance;

    public Account(Customer customer, Type accountType) {
        this.accountNumber = nextAccountNumber++;
        this.customer = customer;
        this.accountType = accountType;
        this.balance = 0.0;
        this.customer.registerAccount();
    }

    public Account(Customer customer, Type accountType, long accountNumber, double balance) {
        this.accountNumber = accountNumber;
        this.customer = customer;
        this.accountType = accountType;
        this.balance = balance;
        this.customer.registerAccount();
        nextAccountNumber = Math.max(nextAccountNumber, accountNumber + 1);
    }

    public void viewDetails() {
        customer.toString();
        System.out.println();
        System.out.println("Account type: " + accountType);
        System.out.println("Balance: " + balance);
        System.out.println("Account feature: " + getAccountFeature());
    }

    public boolean deposit(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) {
            System.out.println("Deposit amount must be greater than zero.");
            return false;
        }

        balance += amount;
        return true;
    }

    public boolean withdraw(double amount) throws InsufficientBalanceException {
        if (!Double.isFinite(amount) || amount <= 0) {
            System.out.println("Withdrawal amount must be greater than zero.");
            return false;
        }
        if (balance - amount < getMinimumBalance()) {
            throw new InsufficientBalanceException(balance, getMinimumBalance(), amount);
        }

        balance -= amount;
        return true;
    }

    protected abstract double getMinimumBalance();

    protected abstract String getAccountFeature();

    public double getAccountBalance() {
        return this.balance;
    }
}
