package model;

// Thrown when a banking rule is broken e.g attempting to withdraw from savings
// The message is written for the user to prevent abrupt crashes

public class BankingException extends Exception {

    public BankingException(String message) {
        super(message);
    }
}