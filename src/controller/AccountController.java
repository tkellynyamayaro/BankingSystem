package controller;

import dao.AccountDAO;
import dao.TransactionDAO;
import model.Account;
import model.BankingException;
import model.ChequeAccount;
import model.InterestBearing;
import model.InvestmentAccount;
import model.SavingsAccount;
import model.Transaction;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles the Open Account, Deposit Funds, Withdraw Funds, View Transaction
 * History and Pay Monthly Interest use cases.
 *
 * It is the only class the account screens talk to. It validates what the
 * user typed, asks the core model to carry out the rule, and then asks the
 * data access layer to save the result.
 */
public class AccountController {

    private AccountDAO accountDAO;
    private TransactionDAO transactionDAO;

    public AccountController() {
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
    }

    /**
     * Opens a new account for a customer.
     *
     * @param accountType   "Savings", "Investment" or "Cheque"
     * @param openingAmount the first deposit, which must be at least
     *                      BWP 500.00 for an Investment account
     */
    public Account openAccount(String customerId, String accountType, String branch,
                               double openingAmount, String employerName,
                               String employerAddress) throws BankingException {

        if (customerId == null || customerId.trim().length() == 0) {
            throw new BankingException("An account must be held by a customer.");
        }
        if (accountType == null) {
            throw new BankingException("Please choose an account type.");
        }

        try {
            String accountNumber = nextAccountNumber();
            Account account;

            if (accountType.equals("Savings")) {
                account = new SavingsAccount(accountNumber, customerId, branch);

            } else if (accountType.equals("Investment")) {
                // The scenario rule: BWP 500.00 minimum to open.
                if (openingAmount < InvestmentAccount.MINIMUM_OPENING_DEPOSIT) {
                    throw new BankingException("An Investment account needs an opening deposit of at least BWP "
                            + String.format("%.2f", InvestmentAccount.MINIMUM_OPENING_DEPOSIT) + ".");
                }
                account = new InvestmentAccount(accountNumber, customerId, branch);

            } else if (accountType.equals("Cheque")) {
                // The scenario rule: only for a person who is working.
                if (employerName == null || employerName.trim().length() == 0) {
                    throw new BankingException("A Cheque account needs the name of your employer.");
                }
                if (employerAddress == null || employerAddress.trim().length() == 0) {
                    throw new BankingException("A Cheque account needs the address of your employer.");
                }
                account = new ChequeAccount(accountNumber, customerId, branch,
                        employerName.trim(), employerAddress.trim());

            } else {
                throw new BankingException("Unknown account type: " + accountType);
            }

            accountDAO.insert(account);

            // Put the opening deposit through the normal deposit path.
            if (openingAmount > 0) {
                deposit(account, openingAmount, "Opening deposit");
            }

            return account;

        } catch (SQLException e) {
            throw new BankingException("The account could not be opened: " + e.getMessage());
        }
    }

    /** Deposits money into an account and saves the new balance. */
    public Transaction deposit(Account account, double amount) throws BankingException {
        return deposit(account, amount, "Deposit");
    }

    /**
     * Deposits money with a description. The rule about the amount lives in
     * the Account class, so this method only orchestrates and saves.
     */
    public Transaction deposit(Account account, double amount, String description)
            throws BankingException {

        if (account == null) {
            throw new BankingException("Please select an account first.");
        }

        Transaction tx = account.deposit(amount, description);

        try {
            accountDAO.update(account);
            transactionDAO.insert(tx);
        } catch (SQLException e) {
            throw new BankingException("The deposit could not be saved: " + e.getMessage());
        }

        return tx;
    }

    /**
     * Withdraws money from an account and saves the new balance.
     * Whether a withdrawal is allowed at all is decided by the account
     * object itself, which is why a Savings account refuses here.
     */
    public Transaction withdraw(Account account, double amount) throws BankingException {

        if (account == null) {
            throw new BankingException("Please select an account first.");
        }

        Transaction tx = account.withdraw(amount);

        try {
            accountDAO.update(account);
            transactionDAO.insert(tx);
        } catch (SQLException e) {
            throw new BankingException("The withdrawal could not be saved: " + e.getMessage());
        }

        return tx;
    }

    /**
     * Pays one month of interest to every interest bearing account.
     *
     * This is where polymorphism does the work. The loop walks through every
     * account and asks only those that implement InterestBearing to pay.
     * Each one uses its own rate, 5% for an Investment account and 0.05% for
     * a Savings account, and a Cheque account is skipped because it does not
     * implement the interface at all.
     *
     * @return the transactions that were posted
     */
    public List<Transaction> payMonthlyInterest() throws BankingException {

        List<Transaction> posted = new ArrayList<Transaction>();

        try {
            List<Account> accounts = accountDAO.findAll();

            for (Account account : accounts) {

                if (account instanceof InterestBearing) {

                    InterestBearing earner = (InterestBearing) account;
                    Transaction tx = earner.payMonthlyInterest();

                    accountDAO.update(account);
                    transactionDAO.insert(tx);
                    posted.add(tx);
                }
            }

        } catch (SQLException e) {
            throw new BankingException("The interest run could not be completed: "
                    + e.getMessage());
        }

        return posted;
    }

    /** Returns every account held by a customer, read back from the database. */
    public List<Account> getAccounts(String customerId) throws BankingException {
        try {
            return accountDAO.findByCustomer(customerId);
        } catch (SQLException e) {
            throw new BankingException("The accounts could not be read: " + e.getMessage());
        }
    }

    /** Returns the transaction history of one account. */
    public List<Transaction> getTransactions(String accountNumber) throws BankingException {
        try {
            return transactionDAO.findByAccount(accountNumber);
        } catch (SQLException e) {
            throw new BankingException("The transactions could not be read: " + e.getMessage());
        }
    }

    /** Reads one account back from the database. */
    public Account getAccount(String accountNumber) throws BankingException {
        try {
            return accountDAO.findByAccountNumber(accountNumber);
        } catch (SQLException e) {
            throw new BankingException("The account could not be read: " + e.getMessage());
        }
    }

    /**
     * Works out the next account number, for example ACC0004.
     *
     * It takes the highest number already in use and adds one, rather than
     * counting the rows. Counting would hand out a number that already
     * exists once an account has been deleted.
     */
    private String nextAccountNumber() throws SQLException {
        int highest = 0;

        for (Account existing : accountDAO.findAll()) {
            String number = existing.getAccountNumber();
            if (number.length() > 3) {
                try {
                    int value = Integer.parseInt(number.substring(3));
                    if (value > highest) {
                        highest = value;
                    }
                } catch (NumberFormatException e) {
                    // Not one of our generated numbers, so it is skipped.
                }
            }
        }

        return String.format("ACC%04d", highest + 1);
    }
}