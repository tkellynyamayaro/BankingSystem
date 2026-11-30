package model;

// Implemented by the accounts that pay monthly interest
// SavingsAccount and InvestmentAccount implement it (ChequeAccount does not)
public interface InterestBearing {

    // Works out the interest due, without paying it
    double calculateMonthlyInterest();

    // Credits the interest and returns the transaction record to be saved
    Transaction payMonthlyInterest() throws BankingException;

    // The monthly rate for this account
    double getInterestRate();
}