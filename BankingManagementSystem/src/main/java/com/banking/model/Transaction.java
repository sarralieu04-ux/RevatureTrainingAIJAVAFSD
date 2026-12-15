package com.banking.model;

import java.math.BigDecimal;
import java.sql.Timestamp;

public class Transaction {
    public final int transactionId;
    public final long accountNumber;
    public final String transactionType;
    public final BigDecimal amount;
    public final String transactionReference;
    public final Timestamp transactionDate;
    public final String customerName;
    public final Long sourceAccountNumber;
    public final Long destinationAccountNumber;

    public Transaction(int transactionId, long accountNumber, String transactionType,
            BigDecimal amount, String transactionReference, Timestamp transactionDate,
            String customerName, Long sourceAccountNumber, Long destinationAccountNumber) {
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.transactionType = transactionType;
        this.amount = amount;
        this.transactionReference = transactionReference;
        this.transactionDate = transactionDate;
        this.customerName = customerName;
        this.sourceAccountNumber = sourceAccountNumber;
        this.destinationAccountNumber = destinationAccountNumber;
    }
}