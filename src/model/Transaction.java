package model;

import java.time.LocalDateTime;

// movement of money on an account
//A transaction belongs to one account

public class Transaction {

    private int txId;
    private String accountNumber;
    private LocalDateTime txDate;
    private TransactionType type;
    private double amount;
    private String description;

    public Transaction(String accountNumber, LocalDateTime txDate,
                       TransactionType type, double amount, String description) {
        this.accountNumber = accountNumber;
        this.txDate = txDate;
        this.type = type;
        this.amount = amount;
        this.description = description;
    }

    public int getTxId() {
        return txId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public LocalDateTime getTxDate() {
        return txDate;
    }

    public TransactionType getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    // The database allocates txId, so it is set after the insert
    public void setTxId(int txId) {
        this.txId = txId;
    }

    @Override
    public String toString() {
        return txDate + "  " + type + "  BWP " + String.format("%.2f", amount)
                + "  " + description;
    }
}