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
        this.customer.registerAccount(); // initailize variables and increase the registered accounts count
    }

    public Account(Customer customer, Type accountType, long accountNumber, double balance) {
        this.accountNumber = accountNumber;
        this.customer = customer;
        this.accountType = accountType; //two different constructors, one for creating a new account and another for loading an existing account from the database
        this.balance = balance;
        this.customer.registerAccount();
        nextAccountNumber = Math.max(nextAccountNumber, accountNumber + 1); //choose between the highest of either the next account number or the current account number + 1, to ensure that the next account number is always unique and sequential
    }

    public void viewDetails() {
        customer.toString();
        System.out.println(); //print out customer details, used in menu option 3
        System.out.println("Account type: " + accountType);
        System.out.println("Balance: " + balance);
        System.out.println("Account feature: " + getAccountFeature());
    }

    public boolean deposit(double amount) {
        if (!Double.isFinite(amount) || amount <= 0) { //checks if argument is finite fouble value
            System.out.println("Deposit amount must be greater than zero.");
            return false;
        }

        balance += amount;
        return true;
    }

    public boolean withdraw(double amount) throws InsufficientBalanceException {
        if (!Double.isFinite(amount) || amount <= 0) {
            System.out.println("Withdrawal amount must be greater than zero.");
            return false; //checks if argument is finite fouble value
        }
        if (balance - amount < getMinimumBalance()) {
            throw new InsufficientBalanceException(balance, getMinimumBalance(), amount);
        } //throw the InsufficientBalanceException if the withdrawal would cause the balance to drop below the minimum balance
        balance -= amount; //reassign balance and return true if the withdrawal is successful
        return true;
    }

    protected abstract double getMinimumBalance();

    protected abstract String getAccountFeature(); //abstract functions that get implemneted in in each subclass respectfully

    public double getAccountBalance() {
        return this.balance; //encapsulation to get account balance.
    }
}
