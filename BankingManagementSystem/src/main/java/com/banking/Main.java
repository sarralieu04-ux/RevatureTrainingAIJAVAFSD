package com.banking; //package

import java.util.List; //
import java.util.Scanner;

import com.banking.model.Account;
import com.banking.model.CurrentAccount;
import com.banking.model.Customer; //importing other important classes from the program
import com.banking.model.SavingsAccount;
import com.banking.model.Transaction;
import com.banking.exception.InvalidAccountException;
import com.banking.exception.InsufficientBalanceException;

import java.io.IOException;
import java.util.logging.FileHandler; //log imports
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;


import java.sql.SQLException; //SQl exception and banking operations interface import
import com.banking.operations.BankingOperations;


public class Main {
    public static void main(String[] args) {

        // Logging setup: writes to banking_log.txt in the project root
        System.setProperty("java.util.logging.SimpleFormatter.format", "%1$tF %1$tT [%4$s] %5$s%n");
        Logger logger = Logger.getLogger("com.banking");
        logger.setUseParentHandlers(false); // keep log lines out of the console menu
        try {
            FileHandler fileHandler = new FileHandler("banking_log.txt", true); // true = keep old entries/keep data persistent
            fileHandler.setFormatter(new SimpleFormatter());
            logger.addHandler(fileHandler);
        } catch (IOException e) { 
            System.out.println("Could not open the log file: " + e.getMessage());
        }

        BankingOperations ops = new BankingOperations();
        List<Customer> currentCustomers;
        List<Account> currentAccounts;
        try {
            currentCustomers = ops.loadCustomers();
            currentAccounts = ops.loadAccounts(currentCustomers);
            System.out.println("Loaded " + currentCustomers.size() + " customers and " + currentAccounts.size() + " accounts from the database.");
            
            logger.info("Loaded " + currentCustomers.size() + " customers and "+ currentAccounts.size() + " accounts from the database.");
            for (Customer loadedCustomer : currentCustomers) {
                logger.info("Customer loaded: ID " + loadedCustomer.customerID + " - " + loadedCustomer.fullName);
            }

        } catch (SQLException e) {
            System.out.println("Database import failed: " + e.getMessage());
            return;
        }



        Scanner sc = new Scanner(System.in);
        while (true) {
            System.out.print("\n\n");;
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
                                currentCustomers.add(newCustomer);
                                logger.info("New customer created: " + newCustomer.fullName + " (ID: " + newCustomer.customerID + ")");
                            } catch (InvalidAccountException e) {
                                System.out.println("Could not create customer: " + e.getMessage());
                            } catch (SQLException e) {
                                System.out.println("Database error: could not save the customer. " + e.getMessage());
                            }
                            continue;
                        }

                        System.out.println("Customer creation cancelled.");
                        continue;
                    case 2:
                        // Code to create bank account
                        System.out.println("====================================");
                        System.out.println("Creating new bank account!");
                        System.out.println("===================================="); 
                        
                        System.out.println("Enter your customer ID:  ");
                        int customerIDInput = sc.nextInt();
                        sc.nextLine();
                        Customer accountCustomer = null;
                        for (Customer cust : currentCustomers) {
                            if (cust.customerID == customerIDInput) {
                                accountCustomer = cust;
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

                        try {
                            ops.addAccount(newAccount);
                        } catch (SQLException e) {
                            accountCustomer.unregisterAccount();
                            System.out.println("Database error: could not save the account. " + e.getMessage());
                            continue;
                        }
                        currentAccounts.add(newAccount);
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
                        for (Account acct : currentAccounts) {
                            if (acct.customer.customerID == detailsCustomerID) {
                                acct.viewDetails();
                                accountFound = true;
                            }
                        }

                        if (!accountFound) {
                            Customer detailsCustomer = null;
                            for (Customer cust : currentCustomers) {
                                if (cust.customerID == detailsCustomerID) {
                                    detailsCustomer = cust;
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
                        for (Customer cust : currentCustomers) {
                            if (cust.customerID == depositCustomerID) {
                                depositCustomer = cust;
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
                            for (Account acct : currentAccounts) {
                                if (acct.customer.customerID == depositCustomerID) {
                                    System.out.println("Account number: " + acct.accountNumber
                                            + " | Type: " + acct.accountType
                                            + " | Balance: " + acct.balance);
                                }
                            }
                            System.out.println("Enter the account number to deposit into: ");
                            long depositAccountNumber = sc.nextLong();
                            sc.nextLine();
                            for (Account acct : currentAccounts) {
                                if (acct.customer.customerID == depositCustomerID
                                        && acct.accountNumber == depositAccountNumber) {
                                    depositAccount = acct;
                                    break;
                                }
                            }
                        } else {
                            for (Account acct : currentAccounts) {
                                if (acct.customer.customerID == depositCustomerID) {
                                    depositAccount = acct;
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

                        try {
                            if (ops.deposit(depositAccount, depositAmount)) {
                                System.out.println("Deposit successful. New balance: " + depositAccount.balance);
                            }
                        } catch (InvalidAccountException e) {
                            System.out.println("Deposit failed: " + e.getMessage());
                        } catch (SQLException e) {
                            System.out.println("Database error: the deposit was not saved. " + e.getMessage());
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
                        for (Customer cust : currentCustomers) {
                            if (cust.customerID == withdrawCustomerID) {
                                withdrawCustomer = cust;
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
                            for (Account acct : currentAccounts) {
                                if (acct.customer.customerID == withdrawCustomerID) {
                                    System.out.println("Account number: " + acct.accountNumber
                                            + " | Type: " + acct.accountType
                                            + " | Balance: " + acct.balance);
                                }
                            }
                            System.out.println("Enter the account number to withdraw from: ");
                            long withdrawAccountNumber = sc.nextLong();
                            sc.nextLine();
                            for (Account acct : currentAccounts) {
                                if (acct.customer.customerID == withdrawCustomerID
                                        && acct.accountNumber == withdrawAccountNumber) {
                                    withdrawAccount = acct;
                                    break;
                                }
                            }
                        } else {
                            for (Account acct : currentAccounts) {
                                if (acct.customer.customerID == withdrawCustomerID) {
                                    withdrawAccount = acct;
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
                            if (ops.withdraw(withdrawAccount, withdrawAmount)) {
                                System.out.println("Withdrawal successful. New balance: " + withdrawAccount.balance);
                            }
                        } catch (InsufficientBalanceException | InvalidAccountException e) {
                            System.out.println("Withdrawal failed: " + e.getMessage());
                        } catch (SQLException e) {
                            System.out.println("Database error: the withdrawal was not saved. " + e.getMessage());
                        }
                        continue;
                    case 6:
                        System.out.println("Enter customer ID: ");
                        int balanceCustomerID = sc.nextInt();
                        sc.nextLine();

                        Customer balanceCustomer = null;
                        for (Customer cust : currentCustomers) {
                            if (cust.customerID == balanceCustomerID) {
                                balanceCustomer = cust;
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
                            for (Account acct : currentAccounts) {
                                if (acct.customer.customerID == balanceCustomerID) {
                                    System.out.println("Account number: " + acct.accountNumber
                                            + " | Type: " + acct.accountType);
                                }
                            }
                            System.out.println("Enter the account number: ");
                            long balanceAccountNumber = sc.nextLong();
                            sc.nextLine();
                            for (Account acct : currentAccounts) {
                                if (acct.customer.customerID == balanceCustomerID
                                        && acct.accountNumber == balanceAccountNumber) {
                                    balanceAccount = acct;
                                    break;
                                }
                            }
                        } else {
                            for (Account acct : currentAccounts) {
                                if (acct.customer.customerID == balanceCustomerID) {
                                    balanceAccount = acct;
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
                        System.out.println("====================================");
                        System.out.println("Transfer Money Between Accounts!");
                        System.out.println("====================================");
                        System.out.println("Enter customer ID: ");

                        Account withdrawTransferAccount = null;
                        Account depositTransferAccount = null;
                        int customernum = sc.nextInt();
                        Customer transferCustomer = null;
                        for (Customer cust : currentCustomers) {
                            if (cust.customerID == customernum) {
                                transferCustomer = cust;
                                break;
                            }
                        }
                        if (transferCustomer == null) {
                            System.out.println("Customer not found.");
                            continue;
                        }
                        String fname = transferCustomer.firstName;
                        String lname = transferCustomer.surname;
                        if (!transferCustomer.hasMultipleAccounts()) {
                            System.out.println(fname + " " + lname + " does not have multiple accounts. Unable to transfer money.");
                            continue;
                        }
                        sc.nextLine(); 

                        System.out.println("This customer " + fname + " " + lname + " has multiple accounts:");
                            for (Account acct : currentAccounts) {
                                if (acct.customer.customerID == transferCustomer.customerID) {
                                    System.out.println("Account number: " + acct.accountNumber
                                            + " | Type: " + acct.accountType
                                            + " | Balance: " + acct.balance);
                                }
                            }
                            System.out.println("Enter the account number to withdraw from (SOURCE ACCOUNT): ");
                            long withdrawAccountNumber = sc.nextLong();
                            sc.nextLine();

                            for (Account acct : currentAccounts) {
                                if (acct.customer.customerID == transferCustomer.customerID
                                        && acct.accountNumber == withdrawAccountNumber) {
                                    withdrawTransferAccount = acct;
                                    break;
                                }
                            }
                            if (withdrawTransferAccount == null) {
                                System.out.println("No matching account found for that customer.");
                                continue;
                            }

                            System.out.println("Enter the account number to deposit to (DESTINATION ACCOUNT): ");
                            long depositAccountNumber = sc.nextLong();
                            sc.nextLine();

                            for (Account acct : currentAccounts) {
                                if (acct.customer.customerID == transferCustomer.customerID
                                        && acct.accountNumber == depositAccountNumber) {
                                    depositTransferAccount = acct;
                                    break;
                                }
                            }
                            if (depositTransferAccount == null) {
                                System.out.println("No matching account found for that customer.");
                                continue;
                            }

                            System.out.println("Accounts Verified. Choose Withdrawal Amount from Account " + withdrawTransferAccount.accountNumber + " to Account " + depositTransferAccount.accountNumber + ": ");
                            double withdrawalAmount = sc.nextDouble();
                            sc.nextLine();

                            try {
                                if (ops.transfer(withdrawTransferAccount, depositTransferAccount, withdrawalAmount)) {
                                    System.out.println("Transfer successful.");
                                    System.out.println("Source account balance: " + withdrawTransferAccount.balance);
                                    System.out.println("Destination account balance: " + depositTransferAccount.balance);
                                }
                            } catch (InsufficientBalanceException | InvalidAccountException e) {
                                System.out.println("Transfer failed: " + e.getMessage());
                            } catch (SQLException e) {
                                System.out.println("Database error: the transfer was not saved. " + e.getMessage());
                            }
                    
                        continue;
                    case 8:
                        System.out.println("====================================");
                        System.out.println("View Account Transaction History!");
                        System.out.println("====================================");
                        System.out.println("Enter account number to view transaction history: ");
                        long historyAccountNumber = sc.nextLong();
                        sc.nextLine();

                        try {
                            List<Transaction> transactions = ops.getTransactionHistory(historyAccountNumber);
                            if (transactions.isEmpty()) {
                                System.out.println("No transactions found for account. "
                                        + historyAccountNumber + ".");
                            } else {
                                System.out.println("Transaction history for account "
                                        + historyAccountNumber + ":");
                                for (Transaction transaction : transactions) {
                                    System.out.println("Transaction ID: " + transaction.transactionId
                                            + " | Account: " + transaction.accountNumber
                                            + " | Type: " + transaction.transactionType
                                            + " | Amount: $" + transaction.amount
                                            + " | Customer: " + transaction.customerName
                                            + " | Source: " + (transaction.sourceAccountNumber == null
                                                    ? "N/A" : transaction.sourceAccountNumber.toString())
                                            + " | Destination: "
                                            + (transaction.destinationAccountNumber == null
                                                    ? "N/A" : transaction.destinationAccountNumber.toString())
                                            + " | Reference: " + transaction.transactionReference
                                            + " | Date: " + transaction.transactionDate);
                                }
                            }
                        } catch (InvalidAccountException e) {
                            System.out.println("Transaction history lookup failed: " + e.getMessage());
                        } catch (SQLException e) {
                            System.out.println("Database error: could not load transaction history. "
                                    + e.getMessage());
                        }
                        continue;
                    case 9:
                        System.out.println("Exiting the system. Thank you!");
                        sc.close();
                        return;
                }
            }
        }
    }

}
