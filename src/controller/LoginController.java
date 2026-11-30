package controller;

import dao.AccountDAO;
import dao.CustomerDAO;
import model.Account;
import model.BankingException;
import model.Customer;

import java.sql.SQLException;
import java.util.List;

/**
 * Handles the Authenticate Customer use case.
 *
 * The view collects the customer number and PIN and passes them here.
 * This class validates the input, asks the data access layer for the
 * customer and asks the Customer object to check its own PIN.
 *
 * There is no GUI code in this class and no SQL either. The SQL belongs
 * to the data access objects and the rule for checking a PIN belongs to
 * the Customer class in the core model.
 */
public class LoginController {

    private CustomerDAO customerDAO;
    private AccountDAO accountDAO;

    public LoginController() {
        this.customerDAO = new CustomerDAO();
        this.accountDAO = new AccountDAO();
    }

    /**
     * Authenticates a customer and returns the Customer object with all of
     * their accounts already loaded, ready for the account screen to display.
     *
     * @throws BankingException if the input is empty, the customer does not
     *                          exist, or the PIN is wrong
     */
    public Customer authenticate(String customerId, String pin) throws BankingException {

        // Input validation is a controller responsibility.
        if (customerId == null || customerId.trim().length() == 0) {
            throw new BankingException("Please enter your customer number.");
        }
        if (pin == null || pin.trim().length() == 0) {
            throw new BankingException("Please enter your PIN.");
        }

        try {
            Customer customer = customerDAO.findById(customerId.trim());

            // The Customer object checks its own PIN, so the PIN never leaves it.
            if (customer == null || !customer.verifyPin(pin.trim())) {
                throw new BankingException("The customer number or PIN is incorrect.");
            }

            // Load the customer's accounts so the account screen can show them.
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