package com.banking.model;
public class Customer {
    /* 
    public static void main (String[] args) {
        return;
    }
    */
    private static int nextCustomerID = 1000;

    public int customerID;
    public String firstName;
    public String surname;
    public String fullName;
    public String email;
    public String PhoneNumber;
    private int accountCount;

    public Customer(String firstName, String surname, String email, String PhoneNumber) {
        this.customerID = nextCustomerID++;
        this.firstName = firstName;
        this.surname = surname;
        this.email = email;
        this.PhoneNumber = PhoneNumber;
        this.fullName = firstName + " " + surname;

        System.out.println("New customer " + this.fullName + " created successfully!");
    }

    void registerAccount() {
        accountCount++;
    }

    public boolean hasMultipleAccounts() {
        return accountCount > 1;
    }

    @Override 
    public String toString() {
        System.out.print("Customer ID: " + this.customerID);
        System.out.print(" || Full Name: " + this.fullName);
        System.out.print("|| Email: " + this.email);
        System.out.print("||Phone Number: " + this.PhoneNumber);
        System.out.print("|| Multiple Accounts: " + this.hasMultipleAccounts());
        return "";
    }

}