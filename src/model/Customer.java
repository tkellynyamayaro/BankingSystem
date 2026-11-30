package model;

import java.util.ArrayList;
import java.util.List;

/**
 * A person or organisation that holds accounts with the bank.
 *
 * A Customer holds one or many Accounts and an Account cannot exist
 * without being held by a Customer, which is the composition relationship
 * shown on the Class Diagram.
 */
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

    /** Adds one of this customer's accounts to the list it holds. */
    public void openAccount(Account account) {
        this.accounts.add(account);
    }

    /**
     * Checks a PIN entered at login. The PIN itself never leaves the object,
     * which is encapsulation protecting the customer's credential.
     */
    public boolean verifyPin(String enteredPin) {
        if (enteredPin == null) {
            return false;
        }
        return this.pin.equals(enteredPin);
    }

    /** Finds one of this customer's accounts by its number. */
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