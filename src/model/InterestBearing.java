package model;

/* The contract for any account that is able to pay monthly interest
INTERFACE: SavingsAccount and InvestmentAccount implement this*/

public interface InterestBearing {

    //Works out the interest due this month but does not pay it

    double calculateMonthlyInterest();

    //Works out the interest, credits it to the account and returns the
    // transaction record so that the controller can save it

    Transaction payMonthlyInterest() throws BankingException;

    //the monthly interest rate used by this account
    double getInterestRate();
}