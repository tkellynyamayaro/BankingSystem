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

// Opening an account, deposits, withdrawals, the transaction history and the
// monthly interest run. It checks the input, asks the account object to apply
// its rule, then saves the result

public class AccountController {

    private AccountDAO accountDAO;
    private TransactionDAO transactionDAO;

    public AccountController() {
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
    }

    // Opens a new account. accountType is "Savings", "Investment" or "Cheque"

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
                // An Investment account needs BWP 500.00 to open
                if (openingAmount < InvestmentAccount.MINIMUM_OPENING_DEPOSIT) {
                    throw new BankingException("An Investment account needs an opening deposit of at least BWP "
                            + String.format("%.2f", InvestmentAccount.MINIMUM_OPENING_DEPOSIT) + ".");
                }
                account = new InvestmentAccount(accountNumber, customerId, branch);

            } else if (accountType.equals("Cheque")) {
                // A Cheque account needs the employer details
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

            // The opening deposit goes through the normal deposit method
            if (openingAmount > 0) {
                deposit(account, openingAmount, "Opening deposit");
            }

            return account;

        } catch (SQLException e) {
            throw new BankingException("The account could not be opened: " + e.getMessage());
        }
    }

    // Deposit with no description given
    public Transaction deposit(Account account, double amount) throws BankingException {
        return deposit(account, amount, "Deposit");
    }

    // Deposit with a description. The rule about the amount is in Account
    // so this method only calls it and saves the result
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

    // Withdraws and saves the new balance. Whether the withdrawal is allowed
    // is decided by the account object, so a Savings account refuses here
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

    // Pays one month of interest. The loop asks every account whether it
    // implements InterestBearing and only those that do are paid, each at its
    // own rate. A Cheque account does not implement it, so it is skipped
    // Returns the transactions that were posted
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

    // Returns a customer's accounts, read back from the database
    public List<Account> getAccounts(String customerId) throws BankingException {
        try {
            return accountDAO.findByCustomer(customerId);
        } catch (SQLException e) {
            throw new BankingException("The accounts could not be read: " + e.getMessage());
        }
    }

    // Returns the transaction history of one account
    public List<Transaction> getTransactions(String accountNumber) throws BankingException {
        try {
            return transactionDAO.findByAccount(accountNumber);
        } catch (SQLException e) {
            throw new BankingException("The transactions could not be read: " + e.getMessage());
        }
    }

    // Reads one account back from the database
    public Account getAccount(String accountNumber) throws BankingException {
        try {
            return accountDAO.findByAccountNumber(accountNumber);
        } catch (SQLException e) {
            throw new BankingException("The account could not be read: " + e.getMessage());
        }
    }

    // Works out the next account number, for example ACC0004. It takes the
    // highest number in use and adds one. Counting the rows instead would
    // reuse a number after an account had been deleted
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
                }
            }
        }

        return String.format("ACC%04d", highest + 1);
    }
}