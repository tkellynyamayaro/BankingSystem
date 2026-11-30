package model;

/** 0.05% monthly. The scenario says: no withdrawals at all. */
public class SavingsAccount extends Account implements InterestBearing {

    private static final double INTEREST_RATE = 0.0005;

    public SavingsAccount(String accountNumber, String customerId, String branch) {
        super(accountNumber, customerId, branch);
    }

    // OVERRIDING: refuses every withdrawal.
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
        return creditInterest(calculateMonthlyInterest());
    }

    @Override
    public double getInterestRate() {
        return INTEREST_RATE;
    }
}