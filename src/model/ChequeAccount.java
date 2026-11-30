package model;

/**
 * For salaries. Withdrawals allowed. Employer details required.
 * Does NOT implement InterestBearing, so it can never earn interest.
 */
public class ChequeAccount extends Account {

    private String employerName;
    private String employerAddress;

    public ChequeAccount(String accountNumber, String customerId, String branch,
                         String employerName, String employerAddress) {
        super(accountNumber, customerId, branch);
        this.employerName = employerName;
        this.employerAddress = employerAddress;
    }

    @Override
    public Transaction withdraw(double amount) throws BankingException {
        checkAmount(amount);
        checkBalance(amount);
        return recordWithdrawal(amount);
    }

    @Override
    public String getAccountType() {
        return "Cheque";
    }

    public String getEmployerName()    { return employerName; }
    public String getEmployerAddress() { return employerAddress; }
}