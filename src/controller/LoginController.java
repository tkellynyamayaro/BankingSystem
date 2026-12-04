package controller;

import dao.AccountDAO;
import dao.CustomerDAO;
import model.Account;
import model.BankingException;
import model.Customer;

import java.sql.SQLException;
import java.util.List;

// Signs a customer in, and registers a new one
public class LoginController {

    private CustomerDAO customerDAO;
    private AccountDAO accountDAO;

    public LoginController() {
        this.customerDAO = new CustomerDAO();
        this.accountDAO = new AccountDAO();
    }

    // Returns the customer with their accounts already loaded, or throws if
    // the input is empty, the customer does not exist or the PIN is wrong
    public Customer authenticate(String customerId, String pin) throws BankingException {


        if (customerId == null || customerId.trim().length() == 0) {
            throw new BankingException("Please enter your customer number.");
        }
        if (pin == null || pin.trim().length() == 0) {
            throw new BankingException("Please enter your PIN.");
        }

        try {
            Customer customer = customerDAO.findById(customerId.trim());


            if (customer == null || !customer.verifyPin(pin.trim())) {
                throw new BankingException("The customer number or PIN is incorrect.");
            }

            // Load the accounts so the next screen can show them
            List<Account> accounts = accountDAO.findByCustomer(customer.getCustomerId());
            for (Account a : accounts) {
                customer.openAccount(a);
            }

            return customer;

        } catch (SQLException e) {
            throw new BankingException("The system could not reach the database: "
                    + e.getMessage());
        }
    }

    // Registers a new customer
    public Customer register(String firstName, String surname, String address,
                             String pin) throws BankingException {

        if (firstName == null || firstName.trim().length() == 0) {
            throw new BankingException("Please enter a first name.");
        }
        if (surname == null || surname.trim().length() == 0) {
            throw new BankingException("Please enter a surname.");
        }
        if (address == null || address.trim().length() == 0) {
            throw new BankingException("Please enter an address.");
        }
        if (pin == null || pin.trim().length() < 4) {
            throw new BankingException("The PIN must be at least 4 digits.");
        }
        if (!pin.trim().matches("[0-9]+")) {
            throw new BankingException("The PIN must be digits only.");
        }

        try {
            Customer customer = new Customer(nextCustomerId(), firstName.trim(),
                    surname.trim(), address.trim(), pin.trim());

            customerDAO.insert(customer);
            return customer;

        } catch (SQLException e) {
            throw new BankingException("The customer could not be saved: " + e.getMessage());
        }
    }

    // Works out the next customer number
    private String nextCustomerId() throws SQLException {
        int highest = 0;

        for (Customer existing : customerDAO.findAll()) {
            String id = existing.getCustomerId();
            if (id.length() > 1) {
                try {
                    int value = Integer.parseInt(id.substring(1));
                    if (value > highest) {
                        highest = value;
                    }
                } catch (NumberFormatException e) {
                    // Not one of the generated numbers, so skip it.
                }
            }
        }

        return "C" + String.format("%03d", highest + 1);
    }
}
