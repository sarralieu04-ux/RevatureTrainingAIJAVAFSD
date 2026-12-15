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
        return -25.0; // $25 minimum overdraft 
    }

    @Override
    protected String getAccountFeature() {
        return "Current account - overdraft limit of 25.0";
    }
}