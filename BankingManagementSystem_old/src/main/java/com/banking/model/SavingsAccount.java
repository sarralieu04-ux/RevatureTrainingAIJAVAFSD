package com.banking.model;

public class SavingsAccount extends Account {
    public SavingsAccount(Customer customer) {
        super(customer, Type.SAVINGS);
    }

    @Override
    protected double getMinimumBalance() {
        return 100.0;
    }

    @Override
    protected String getAccountFeature() {
        return "Savings account - The account needs a minimum balance of $100.0";
    }
}
