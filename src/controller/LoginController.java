package controller;

import dao.AccountDAO;
import dao.CustomerDAO;
import model.Account;
import model.BankingException;
import model.Customer;

import java.sql.SQLException;
import java.util.List;

// Signs a customer in. It checks the input is not empty, asks CustomerDAO
// for the customer and asks the Customer object to check its own PIN

public class LoginController {

    private CustomerDAO customerDAO;
    private AccountDAO accountDAO;

    public LoginController() {
        this.customerDAO = new CustomerDAO();
        this.accountDAO = new AccountDAO();
    }

    // Returns the customer with their accounts already loaded or throws if
    // the input is empty, the customer does not exist or the PIN is wrong

    public Customer authenticate(String customerId, String pin) throws BankingException {

        // Checking the input is not empty is this class's job
        if (customerId == null || customerId.trim().length() == 0) {
            throw new BankingException("Please enter your customer number.");
        }
        if (pin == null || pin.trim().length() == 0) {
            throw new BankingException("Please enter your PIN.");
        }

        try {
            Customer customer = customerDAO.findById(customerId.trim());

            // The Customer object checks its own PIN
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
}