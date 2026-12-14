package com.banking.model;

public class CurrentAccount extends Account {
    public CurrentAccount(Customer customer) {
        super(customer, Type.CURRENT);
    }

    public CurrentAccount(Customer customer, long accountNumber, double balance) {
        super(customer, Type.CURRENT, accountNumber, balance);
    }

    @Override
    protected double getMinimumBalance() {
        return -500.0;
    }

    @Override
    protected String getAccountFeature() {
        return "Current account - overdraft limit of 500.0";
    }
}