package model;

import java.util.ArrayList;
import java.util.List;

// A customer of the bank. A customer holds one or more accounts
// an account cannot exist without a customer

public class Customer {

    private String customerId;
    private String firstName;
    private String surname;
    private String address;
    private String pin;
    private List<Account> accounts;

    public Customer(String customerId, String firstName, String surname,
                    String address, String pin) {
        this.customerId = customerId;
        this.firstName = firstName;
        this.surname = surname;
        this.address = address;
        this.pin = pin;
        this.accounts = new ArrayList<Account>();
    }

    // Adds an account to the list this customer holds.
    public void openAccount(Account account) {
        this.accounts.add(account);
    }

    // Checks a PIN typed at login. The stored PIN never leaves this object.
    public boolean verifyPin(String enteredPin) {
        if (enteredPin == null) {
            return false;
        }
        return this.pin.equals(enteredPin);
    }

    // Finds one of this customer's accounts by number.
    public Account findAccount(String accountNumber) {
        for (Account a : accounts) {
            if (a.getAccountNumber().equals(accountNumber)) {
                return a;
            }
        }
        return null;
    }

    public String getCustomerId() {
        return customerId;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getSurname() {
        return surname;
    }

    public String getFullName() {
        return firstName + " " + surname;
    }

    public String getAddress() {
        return address;
    }

    public String getPin() {
        return pin;
    }

    public List<Account> getAccounts() {
        return accounts;
    }

    @Override
    public String toString() {
        return customerId + "  " + getFullName();
    }
}