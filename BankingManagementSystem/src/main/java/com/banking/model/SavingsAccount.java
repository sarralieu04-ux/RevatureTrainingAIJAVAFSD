package com.banking.model;

import com.banking.exception.InsufficientBalanceException;

public class SavingsAccount extends Account {
    public static final double MINIMUM_BALANCE = 100.0;

    public SavingsAccount(Customer customer) {
        super(customer, Type.SAVINGS);
    }

    
    public SavingsAccount(Customer customer, long accountNumber, double balance) {
        super(customer, Type.SAVINGS, accountNumber, balance);
    }
        

    public static void validateOpeningDeposit(double amount) throws InsufficientBalanceException {
        if (!Double.isFinite(amount) || amount < MINIMUM_BALANCE) {
            throw new InsufficientBalanceException(
                    "A savings account needs an opening deposit of at least $" + MINIMUM_BALANCE + ".");
        }
    }

    @Override
    protected double getMinimumBalance() {
        return MINIMUM_BALANCE;
    }

    @Override
    protected String getAccountFeature() {
        return "Savings account - The account needs a minimum balance of $" + MINIMUM_BALANCE;
    }
}
