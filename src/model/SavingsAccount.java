package model;

//Savings account, deposits are allowed, withdrawals are not
//it pays 0.05% interest a month on the balance

public class SavingsAccount extends Account implements InterestBearing {

    private static final double INTEREST_RATE = 0.0005;

    public SavingsAccount(String accountNumber, String customerId, String branch) {
        super(accountNumber, customerId, branch);
    }

    // A Savings account does not allow withdrawals
    @Override
    public Transaction withdraw(double amount) throws BankingException {
        throw new BankingException("Withdrawals are not allowed on a Savings account.");
    }

    @Override
    public String getAccountType() {
        return "Savings";
    }

    @Override
    public double calculateMonthlyInterest() {
        return getBalance() * INTEREST_RATE;
    }

    @Override
    public Transaction payMonthlyInterest() throws BankingException {
        double interest = calculateMonthlyInterest();
        return creditInterest(interest);
    }

    @Override
    public double getInterestRate() {
        return INTEREST_RATE;
    }
}