package model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * ABSTRACTION: says WHAT an account does, not HOW.
 * ENCAPSULATION: every field private; the balance changes only
 * through deposit() and withdraw().
 */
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

    // ABSTRACT: each subclass must write its own version.
    public abstract Transaction withdraw(double amount) throws BankingException;

    public abstract String getAccountType();

    // OVERLOADING, version 1: amount only.
    public Transaction deposit(double amount) throws BankingException {
        return deposit(amount, "Deposit");
    }

    // OVERLOADING, version 2: same name, different parameter list.
    public Transaction deposit(double amount, String description) throws BankingException {
        checkAmount(amount);
        this.balance = this.balance + amount;
        return addTransaction(TxType.DEPOSIT, amount, description);
    }

    // Used by the two interest bearing accounts.
    protected Transaction creditInterest(double amount) throws BankingException {
        checkAmount(amount);
        this.balance = this.balance + amount;
        return addTransaction(TxType.INTEREST, amount, "Monthly interest");
    }

    // Used by the subclasses that allow withdrawals.
    protected Transaction recordWithdrawal(double amount) {
        this.balance = this.balance - amount;
        return addTransaction(TxType.WITHDRAWAL, amount, "Withdrawal");
    }

    // ---- rules shared by all three account types ----

    protected void checkAmount(double amount) throws BankingException {
        if (amount <= 0) {
            throw new BankingException("Amount must be greater than zero.");
        }
    }

    protected void checkBalance(double amount) throws BankingException {
        if (amount > this.balance) {
            throw new BankingException("Insufficient funds. The balance is BWP "
                    + String.format("%.2f", this.balance) + ".");
        }
    }

    protected Transaction addTransaction(TxType type, double amount, String description) {
        Transaction tx = new Transaction(this.accountNumber, LocalDateTime.now(),
                type, amount, description);
        this.transactions.add(tx);
        return tx;
    }

    // ---- getters ----

    public String getAccountNumber() { return accountNumber; }
    public String getCustomerId()    { return customerId; }
    public double getBalance()       { return balance; }
    public String getBranch()        { return branch; }
    public LocalDate getDateOpened() { return dateOpened; }
    public List<Transaction> getTransactions() { return transactions; }

    /** Used by the data access layer in Part 5 to restore a stored row. */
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