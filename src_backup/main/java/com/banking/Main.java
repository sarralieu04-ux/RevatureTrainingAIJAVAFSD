package com.banking;

import java.util.Scanner;


import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer;
import com.banking.model.SavingsAccount;
import com.banking.exception.InvalidAccountException;
import com.banking.exception.InsufficientBalanceException;

import java.sql.Connection;
import java.sql.SQLException;
import com.banking.operations.BankingOperations;

import com.banking.database.DBConnection; 


public class Main {
    public static void main(String[] args) {
        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("Connected to MySQL database: " + conn.getCatalog());
        } catch (SQLException e) {
            System.out.println("Database connection failed: " + e.getMessage());
        }

        Scanner sc = new Scanner(System.in);
        BankingOperations ops = new BankingOperations();
        Customer[] currentCustomers = new Customer[100]; //create an array of current customers with assumed max size of 100 customers
        int customerCount = 0;
        Account[] currentAccounts = new Account[100];
        int accountCount = 0;
        while (true) {
            System.out.println("====================================");
            System.out.println("Welcome to the Banking Management System");
            System.out.println("====================================");

            System.out.println("1. Create Customer\r\n" + //
                            "2. Create Bank Account\r\n" + //
                            "3. View Customer Details\r\n" + //
                            "4. Deposit Money\r\n" + //
                            "5. Withdraw Money\r\n" + //
                            "6. Check Account Balance\r\n" + //
                            "7. Transfer Money\r\n" + //
                            "8. View Transaction History\r\n" + 
                            "9. Exit\r\n" + //
                            " YOUR RESPONSE(1-9):\r\n " +
                            "");
            int choice = sc.nextInt();
            sc.nextLine();
            if (choice > 9 || choice < 1) {
                System.out.println("Invalid choice. Please select a valid option (1-9). Try again");
            } else {
                switch (choice) {
                    case 1:
                        System.out.println("====================================");
                        System.out.println("Creating new customer!");
                        System.out.println("====================================");


                        System.out.println("Enter new customer first name:  ");
                        String firstName = sc.nextLine();
                        
                        System.out.println("Enter new customer Surname:  ");
                        String surname = sc.nextLine();
                        
                        System.out.println("Enter new customer Email (MUST END WITH '.email.com')");
                        String email = sc.nextLine();
                        
                        System.out.println("Enter new customer Phone Number:  ");
                        String phoneNumber = sc.nextLine();
                        
                        
                        System.out.println("Confirm creating new customer " + firstName + " " + surname + " with email: " + email + " and phone number: " + phoneNumber + "? (Y/N)");
                        String confirm = sc.nextLine();

                        if (confirm.equalsIgnoreCase("Y")) {
                            try {
                                Customer newCustomer = new Customer(firstName, surname, email, phoneNumber);
                                ops.addCustomer(newCustomer);
                                currentCustomers[customerCount++] = newCustomer;
                                System.out.println("New customer " + newCustomer.fullName
                                        + " created successfully! Customer ID: " + newCustomer.customerID);
                            } catch (InvalidAccountException e) {
                                System.out.println("Could not create customer: " + e.getMessage());
                            } catch (SQLException e) {
                                System.out.println("Database error: could not save the customer. " + e.getMessage());
                            }
                            continue;
                        }

                    case 2:
                        // Code to create bank account
                        System.out.println("====================================");
                        System.out.println("Creating new bank account!");
                        System.out.println("===================================="); 
                        
                        System.out.println("Enter your customer ID:  ");
                        int customerIDInput = sc.nextInt();
                        sc.nextLine();
                        Customer accountCustomer = null;
                        for (int i = 0; i < customerCount; i++) {
                            if (currentCustomers[i].customerID == customerIDInput) {
                                accountCustomer = currentCustomers[i];
                                break;
                            }
                        }
                        if (accountCustomer == null) {
                            System.out.println("Customer not found. Please try again.");
                            continue;
                        }

                        System.out.println("Customer found. Hello " + accountCustomer.fullName);
                        System.out.println("Select account type:");
                        System.out.println("1. Savings");
                        System.out.println("2. Current");
                        int accountTypeChoice = sc.nextInt();
                        sc.nextLine();

                        Account newAccount;
                        if (accountTypeChoice == 1) {
                            System.out.println("Enter the opening deposit (minimum $" + SavingsAccount.MINIMUM_BALANCE + "): ");
                            double openingDeposit = sc.nextDouble();
                            sc.nextLine();
                            try {
                                SavingsAccount.validateOpeningDeposit(openingDeposit);
                            } catch (InsufficientBalanceException e) {
                                System.out.println("Could not create account: " + e.getMessage());
                                continue;
                            }
                            newAccount = new SavingsAccount(accountCustomer);
                            newAccount.deposit(openingDeposit);
                        } else if (accountTypeChoice == 2) {
                            newAccount = new CurrentAccount(accountCustomer);
                        } else {
                            System.out.println("Invalid account type. Please select 1 or 2.");
                            continue;
                        }

                        if (accountCount == currentAccounts.length) {
                            System.out.println("Account storage is full.");
                            continue;
                        }

                        currentAccounts[accountCount++] = newAccount;
                        System.out.println("Account created successfully!");
                        System.out.println("Account number: " + newAccount.accountNumber);
                        System.out.println("Account type: " + newAccount.accountType);
                        System.out.println("Initial balance: " + newAccount.balance);
                        continue;
                    case 3:
                        System.out.println("====================================");
                        System.out.println("View customer details!");
                        System.out.println("====================================");
                        System.out.println("Enter customer ID: ");
                        int detailsCustomerID = sc.nextInt();
                        sc.nextLine();

                        boolean accountFound = false;
                        for (int i = 0; i < accountCount; i++) {
                            if (currentAccounts[i].customer.customerID == detailsCustomerID) {
                                currentAccounts[i].viewDetails();
                                accountFound = true;
                            }
                        }

                        if (!accountFound) {
                            Customer detailsCustomer = null;
                            for (int i = 0; i < customerCount; i++) {
                                if (currentCustomers[i].customerID == detailsCustomerID) {
                                    detailsCustomer = currentCustomers[i];
                                    break;
                                }
                            }

                            if (detailsCustomer != null) {
                                detailsCustomer.toString();
                                System.out.println();
                            } else {
                                System.out.println("Customer not found.");
                            }
                        }
                        continue;
                    case 4:
                        System.out.println("====================================");
                        System.out.println("Deposit money!");
                        System.out.println("====================================");
                        System.out.println("Enter customer ID: ");
                        int depositCustomerID = sc.nextInt();
                        sc.nextLine();

                        Customer depositCustomer = null;
                        for (int i = 0; i < customerCount; i++) {
                            if (currentCustomers[i].customerID == depositCustomerID) {
                                depositCustomer = currentCustomers[i];
                                break;
                            }
                        }
                        if (depositCustomer == null) {
                            System.out.println("Customer not found.");
                            continue;
                        }

                        Account depositAccount = null;
                        if (depositCustomer.hasMultipleAccounts()) {
                            System.out.println("This customer has multiple accounts:");
                            for (int i = 0; i < accountCount; i++) {
                                if (currentAccounts[i].customer.customerID == depositCustomerID) {
                                    System.out.println("Account number: " + currentAccounts[i].accountNumber
                                            + " | Type: " + currentAccounts[i].accountType
                                            + " | Balance: " + currentAccounts[i].balance);
                                }
                            }
                            System.out.println("Enter the account number to deposit into: ");
                            long depositAccountNumber = sc.nextLong();
                            sc.nextLine();
                            for (int i = 0; i < accountCount; i++) {
                                if (currentAccounts[i].customer.customerID == depositCustomerID
                                        && currentAccounts[i].accountNumber == depositAccountNumber) {
                                    depositAccount = currentAccounts[i];
                                    break;
                                }
                            }
                        } else {
                            for (int i = 0; i < accountCount; i++) {
                                if (currentAccounts[i].customer.customerID == depositCustomerID) {
                                    depositAccount = currentAccounts[i];
                                    break;
                                }
                            }
                        }

                        if (depositAccount == null) {
                            System.out.println("No matching account found for that customer.");
                            continue;
                        }

                        System.out.println("Deposit amount: ");
                        double depositAmount = sc.nextDouble();
                        sc.nextLine();
                        System.out.println("Confirm deposit of " + depositAmount + " to account "
                                + depositAccount.accountNumber + "? (Y/N)");
                        String depositConfirmation = sc.nextLine();
                        if (!depositConfirmation.equalsIgnoreCase("Y")) {
                            System.out.println("Deposit cancelled.");
                            continue;
                        }

                        if (depositAccount.deposit(depositAmount)) {
                            System.out.println("Deposit successful. New balance: " + depositAccount.balance);
                        }
                        continue;
                    case 5:
                        System.out.println("====================================");
                        System.out.println("Withdraw money!");
                        System.out.println("====================================");
                        System.out.println("Enter customer ID: ");
                        int withdrawCustomerID = sc.nextInt();
                        sc.nextLine();

                        Customer withdrawCustomer = null;
                        for (int i = 0; i < customerCount; i++) {
                            if (currentCustomers[i].customerID == withdrawCustomerID) {
                                withdrawCustomer = currentCustomers[i];
                                break;
                            }
                        }
                        if (withdrawCustomer == null) {
                            System.out.println("Customer not found.");
                            continue;
                        }

                        Account withdrawAccount = null;
                        if (withdrawCustomer.hasMultipleAccounts()) {
                            System.out.println("This customer has multiple accounts:");
                            for (int i = 0; i < accountCount; i++) {
                                if (currentAccounts[i].customer.customerID == withdrawCustomerID) {
                                    System.out.println("Account number: " + currentAccounts[i].accountNumber
                                            + " | Type: " + currentAccounts[i].accountType
                                            + " | Balance: " + currentAccounts[i].balance);
                                }
                            }
                            System.out.println("Enter the account number to withdraw from: ");
                            long withdrawAccountNumber = sc.nextLong();
                            sc.nextLine();
                            for (int i = 0; i < accountCount; i++) {
                                if (currentAccounts[i].customer.customerID == withdrawCustomerID
                                        && currentAccounts[i].accountNumber == withdrawAccountNumber) {
                                    withdrawAccount = currentAccounts[i];
                                    break;
                                }
                            }
                        } else {
                            for (int i = 0; i < accountCount; i++) {
                                if (currentAccounts[i].customer.customerID == withdrawCustomerID) {
                                    withdrawAccount = currentAccounts[i];
                                    break;
                                }
                            }
                        }

                        if (withdrawAccount == null) {
                            System.out.println("No matching account found for that customer.");
                            continue;
                        }

                        System.out.println("Withdrawal amount: ");
                        double withdrawAmount = sc.nextDouble();
                        sc.nextLine();
                        System.out.println("Confirm withdrawal of " + withdrawAmount + " from account "
                                + withdrawAccount.accountNumber + "? (Y/N)");
                        String withdrawConfirmation = sc.nextLine();
                        if (!withdrawConfirmation.equalsIgnoreCase("Y")) {
                            System.out.println("Withdrawal cancelled.");
                            continue;
                        }

                        try {
                            if (withdrawAccount.withdraw(withdrawAmount)) {
                                System.out.println("Withdrawal successful. New balance: " + withdrawAccount.balance);
                            }
                        } catch (InsufficientBalanceException e) {
                            System.out.println("Withdrawal failed: " + e.getMessage());
                        }
                        continue;
                    case 6:
                        System.out.println("Enter customer ID: ");
                        int balanceCustomerID = sc.nextInt();
                        sc.nextLine();

                        Customer balanceCustomer = null;
                        for (int i = 0; i < customerCount; i++) {
                            if (currentCustomers[i].customerID == balanceCustomerID) {
                                balanceCustomer = currentCustomers[i];
                                break;
                            }
                        }
                        if (balanceCustomer == null) {
                            System.out.println("Customer not found.");
                            continue;
                        }

                        Account balanceAccount = null;
                        if (balanceCustomer.hasMultipleAccounts()) {
                            System.out.println("This customer has multiple accounts:");
                            for (int i = 0; i < accountCount; i++) {
                                if (currentAccounts[i].customer.customerID == balanceCustomerID) {
                                    System.out.println("Account number: " + currentAccounts[i].accountNumber
                                            + " | Type: " + currentAccounts[i].accountType);
                                }
                            }
                            System.out.println("Enter the account number: ");
                            long balanceAccountNumber = sc.nextLong();
                            sc.nextLine();
                            for (int i = 0; i < accountCount; i++) {
                                if (currentAccounts[i].customer.customerID == balanceCustomerID
                                        && currentAccounts[i].accountNumber == balanceAccountNumber) {
                                    balanceAccount = currentAccounts[i];
                                    break;
                                }
                            }
                        } else {
                            for (int i = 0; i < accountCount; i++) {
                                if (currentAccounts[i].customer.customerID == balanceCustomerID) {
                                    balanceAccount = currentAccounts[i];
                                    break;
                                }
                            }
                        }

                        if (balanceAccount == null) {
                            System.out.println("No matching account found for that customer.");
                            continue;
                        }

                        System.out.println("Account balance: " + balanceAccount.getAccountBalance());
                        continue;
                    case 7:
                        // Code to transfer money
                        continue;
                    case 8:
                        // Code to view transaction history
                        continue;
                    case 9:
                        System.out.println("Exiting the system. Thank you!");
                        return;
                }
            //break;
            }
            //break;
        }
    }

}
