package model;

/** 5% monthly. Withdrawals allowed. BWP 500.00 to open. */
public class InvestmentAccount extends Account implements InterestBearing {

    private static final double INTEREST_RATE = 0.05;
    public static final double MINIMUM_OPENING_DEPOSIT = 500.00;

    public InvestmentAccount(String accountNumber, String customerId, String branch) {
        super(accountNumber, customerId, branch);
    }

    // OVERRIDING: allowed, but only up to the balance.
    @Override
    public Transaction withdraw(double amount) throws BankingException {
        checkAmount(amount);
        checkBalance(amount);
        return recordWithdrawal(amount);
    }

    @Override
    public String getAccountType() {
        return "Investment";
    }

    @Override
    public double calculateMonthlyInterest() {
        return getBalance() * INTEREST_RATE;
    }

    @Override
    public Transaction payMonthlyInterest() throws BankingException {
        return creditInterest(calculateMonthlyInterest());
    }

    @Override
    public double getInterestRate() {
        return INTEREST_RATE;
    }
}