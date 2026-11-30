package model;

import java.time.LocalDateTime;

// One movement of money on an account

public class Transaction {

    private int txId;
    private String accountNumber;
    private LocalDateTime txDate;
    private TxType type;
    private double amount;
    private String description;

    public Transaction(String accountNumber, LocalDateTime txDate,
                       TxType type, double amount, String description) {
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

    public TxType getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    //Set by the data access layer once the database has allocated the key
    public void setTxId(int txId) {
        this.txId = txId;
    }

    @Override
    public String toString() {
        return txDate + "  " + type + "  BWP " + String.format("%.2f", amount)
                + "  " + description;
    }
}