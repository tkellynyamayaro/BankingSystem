package model;

//Thrown whenever a banking rule is broken e.g withdrawal from Savings account or deposit of a negative amount

public class BankingException extends Exception {

    public BankingException(String message) {
        super(message);
    }
}