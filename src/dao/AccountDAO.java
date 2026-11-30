package dao;

import model.Account;
import model.ChequeAccount;
import model.InvestmentAccount;
import model.SavingsAccount;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * The data access object for the Accounts table.
 *
 * All three account types are stored in one table. The accountType column
 * records which subclass the row belongs to, so buildAccount() can create
 * the correct object again when the row is read back.
 */
public class AccountDAO {

    /** CREATE: writes a new account row. */
    public void insert(Account account) throws SQLException {
        String sql = "INSERT INTO Accounts (accountNumber, customerId, accountType, balance, "
                + "branch, dateOpened, employerName, employerAddress) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, account.getAccountNumber());
        ps.setString(2, account.getCustomerId());
        ps.setString(3, account.getAccountType());
        ps.setDouble(4, account.getBalance());
        ps.setString(5, account.getBranch());
        ps.setDate(6, java.sql.Date.valueOf(account.getDateOpened()));

        // The employer columns are used by a Cheque account only.
        if (account instanceof ChequeAccount) {
            ChequeAccount cheque = (ChequeAccount) account;
            ps.setString(7, cheque.getEmployerName());
            ps.setString(8, cheque.getEmployerAddress());
        } else {
            ps.setString(7, null);
            ps.setString(8, null);
        }

        ps.executeUpdate();
        ps.close();
        con.close();
    }

    /** READ: finds one account by its number, or returns null. */
    public Account findByAccountNumber(String accountNumber) throws SQLException {
        String sql = "SELECT * FROM Accounts WHERE accountNumber = ?";

        Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, accountNumber);
        ResultSet rs = ps.executeQuery();

        Account account = null;
        if (rs.next()) {
            account = buildAccount(rs);
        }

        rs.close();
        ps.close();
        con.close();
        return account;
    }

    /** READ: returns every account held by one customer. */
    public List<Account> findByCustomer(String customerId) throws SQLException {
        String sql = "SELECT * FROM Accounts WHERE customerId = ? ORDER BY accountNumber";

        Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, customerId);
        ResultSet rs = ps.executeQuery();

        List<Account> accounts = new ArrayList<Account>();
        while (rs.next()) {
            accounts.add(buildAccount(rs));
        }

        rs.close();
        ps.close();
        con.close();
        return accounts;
    }

    /** READ: returns every account in the bank, used by the interest run. */
    public List<Account> findAll() throws SQLException {
        String sql = "SELECT * FROM Accounts ORDER BY accountNumber";

        Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        List<Account> accounts = new ArrayList<Account>();
        while (rs.next()) {
            accounts.add(buildAccount(rs));
        }

        rs.close();
        ps.close();
        con.close();
        return accounts;
    }

    /** UPDATE: saves the new balance after a transaction. */
    public void update(Account account) throws SQLException {
        String sql = "UPDATE Accounts SET balance = ? WHERE accountNumber = ?";

        Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);

        ps.setDouble(1, account.getBalance());
        ps.setString(2, account.getAccountNumber());
        ps.executeUpdate();

        ps.close();
        con.close();
    }

    /**
     * DELETE: removes an account. The transactions belonging to it are
     * removed with it by the ON DELETE CASCADE foreign key.
     */
    public void delete(String accountNumber) throws SQLException {
        String sql = "DELETE FROM Accounts WHERE accountNumber = ?";

        Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, accountNumber);
        ps.executeUpdate();

        ps.close();
        con.close();
    }

    /**
     * Builds the correct Account subclass out of the current row.
     * The accountType column decides which object is created, and the
     * stored balance and date are put back onto it.
     */
    private Account buildAccount(ResultSet rs) throws SQLException {
        String accountNumber = rs.getString("accountNumber");
        String customerId = rs.getString("customerId");
        String accountType = rs.getString("accountType");
        String branch = rs.getString("branch");

        Account account;
        if (accountType.equals("Savings")) {
            account = new SavingsAccount(accountNumber, customerId, branch);
        } else if (accountType.equals("Investment")) {
            account = new InvestmentAccount(accountNumber, customerId, branch);
        } else {
            account = new ChequeAccount(accountNumber, customerId, branch,
                    rs.getString("employerName"), rs.getString("employerAddress"));
        }

        account.restore(rs.getDouble("balance"), rs.getDate("dateOpened").toLocalDate());

        return account;
    }
}