package model;

// Cheque account, used for salaries
// Deposits and withdrawals are both allowed &employer details are required to open one
// It does not implement InterestBearing so it earns no interest

public class ChequeAccount extends Account {

    private String employerName;
    private String employerAddress;

    public ChequeAccount(String accountNumber, String customerId, String branch,
                         String employerName, String employerAddress) {
        super(accountNumber, customerId, branch);
        this.employerName = employerName;
        this.employerAddress = employerAddress;
    }

    // A withdrawal is allowed, up to the balance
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

    public String getEmployerName() {
        return employerName;
    }

    public String getEmployerAddress() {
        return employerAddress;
    }
}