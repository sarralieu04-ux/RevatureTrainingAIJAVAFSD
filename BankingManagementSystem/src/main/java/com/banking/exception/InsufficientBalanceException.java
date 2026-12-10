package com.banking.exception;

public class InsufficientBalanceException extends Exception {

    public InsufficientBalanceException(String message) {
        super(message);
    }

    public InsufficientBalanceException(double balance, double minimumBalance, double amount) {
        super(String.format(
                "Insufficient funds. Balance: %.2f, requested: %.2f, minimum balance for this account: %.2f.",
                balance, amount, minimumBalance));
    }
}