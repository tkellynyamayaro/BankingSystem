package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// What every account has and can do.
// It is abstract. every account is either Savings, Investment or Cheque
// fields are private so the balance can only change through deposit() and withdraw()

public abstract class Account {

    private String accountNumber;
    private String customerId;
    private double balance;
    private String branch;
    private LocalDate dateOpened;
    private List<Transaction> transactions;

    public Account(String accountNumber, String customerId, String branch) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.branch = branch;
        this.balance = 0.0;
        this.dateOpened = LocalDate.now();
        this.transactions = new ArrayList<Transaction>();
    }

    // Each subclass supplies its own withdrawal rule
    public abstract Transaction withdraw(double amount) throws BankingException;

    // Each subclass reports its own type
    public abstract String getAccountType();

    // Deposit with no description given
    public Transaction deposit(double amount) throws BankingException {
        return deposit(amount, "Deposit");
    }

    // Deposit with a description. Same name as the version above, different
    // parameters
    public Transaction deposit(double amount, String description) throws BankingException {
        checkAmount(amount);
        this.balance = this.balance + amount;
        return addTransaction(TransactionType.DEPOSIT, amount, description);
    }

    // Credits interest. Protected, so only the subclasses can call it
    protected Transaction creditInterest(double amount) throws BankingException {
        checkAmount(amount);
        this.balance = this.balance + amount;
        return addTransaction(TransactionType.INTEREST, amount, "Monthly interest");
    }

    // Takes the money off the balance and records it. A subclass calls this
    // once it has checked its own rules
    protected Transaction recordWithdrawal(double amount) {
        this.balance = this.balance - amount;
        return addTransaction(TransactionType.WITHDRAWAL, amount, "Withdrawal");
    }

    // An amount must be greater than zero
    protected void checkAmount(double amount) throws BankingException {
        if (amount <= 0) {
            throw new BankingException("Amount must be greater than zero.");
        }
    }

    // An account may not be overdrawn
    protected void checkBalance(double amount) throws BankingException {
        if (amount > this.balance) {
            throw new BankingException("Insufficient funds. The balance is BWP "
                    + String.format("%.2f", this.balance) + ".");
        }
    }

    // Creates the transaction record and keeps it with the account
    protected Transaction addTransaction(TransactionType type, double amount, String description) {
        Transaction tx = new Transaction(this.accountNumber, LocalDateTime.now(),
                type, amount, description);
        this.transactions.add(tx);
        return tx;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getCustomerId() {
        return customerId;
    }

    public double getBalance() {
        return balance;
    }

    public String getBranch() {
        return branch;
    }

    public LocalDate getDateOpened() {
        return dateOpened;
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    // Puts the stored balance and date back onto an account read from the databaseS
    public void restore(double balance, LocalDate dateOpened) {
        this.balance = balance;
        this.dateOpened = dateOpened;
    }

    @Override
    public String toString() {
        return getAccountType() + " " + accountNumber
                + "  BWP " + String.format("%.2f", balance);
    }
}