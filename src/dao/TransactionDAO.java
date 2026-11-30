package dao;

import model.Transaction;
import model.TxType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * The data access object for the Transactions table.
 *
 * Every deposit, withdrawal and interest payment is written here, which
 * gives the transaction history the customer views, and the audit trail.
 */
public class TransactionDAO {

    /**
     * CREATE: writes a new transaction row. The txId is allocated by the
     * database and is read back onto the object afterwards.
     */
    public void insert(Transaction tx) throws SQLException {
        String sql = "INSERT INTO Transactions (accountNumber, txDate, txType, amount, description) "
                + "VALUES (?, ?, ?, ?, ?)";

        Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);

        ps.setString(1, tx.getAccountNumber());
        ps.setTimestamp(2, java.sql.Timestamp.valueOf(tx.getTxDate()));
        ps.setString(3, tx.getType().toString());
        ps.setDouble(4, tx.getAmount());
        ps.setString(5, tx.getDescription());
        ps.executeUpdate();

        ResultSet keys = ps.getGeneratedKeys();
        if (keys.next()) {
            tx.setTxId(keys.getInt(1));
        }

        keys.close();
        ps.close();
        con.close();
    }

    /** READ: returns the transaction history of one account, newest first. */
    public List<Transaction> findByAccount(String accountNumber) throws SQLException {
        String sql = "SELECT * FROM Transactions WHERE accountNumber = ? ORDER BY txDate DESC";

        Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, accountNumber);
        ResultSet rs = ps.executeQuery();

        List<Transaction> list = new ArrayList<Transaction>();
        while (rs.next()) {
            list.add(buildTransaction(rs));
        }

        rs.close();
        ps.close();
        con.close();
        return list;
    }

    /** READ: returns every transaction in the system. */
    public List<Transaction> findAll() throws SQLException {
        String sql = "SELECT * FROM Transactions ORDER BY txDate DESC";

        Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        List<Transaction> list = new ArrayList<Transaction>();
        while (rs.next()) {
            list.add(buildTransaction(rs));
        }

        rs.close();
        ps.close();
        con.close();
        return list;
    }

    /** UPDATE: corrects the description of a posted transaction. */
    public void update(Transaction tx) throws SQLException {
        String sql = "UPDATE Transactions SET description = ? WHERE txId = ?";

        Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, tx.getDescription());
        ps.setInt(2, tx.getTxId());
        ps.executeUpdate();

        ps.close();
        con.close();
    }

    /** DELETE: removes one transaction row. */
    public void delete(int txId) throws SQLException {
        String sql = "DELETE FROM Transactions WHERE txId = ?";

        Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, txId);
        ps.executeUpdate();

        ps.close();
        con.close();
    }

    /** Builds a Transaction object out of the current row of a result set. */
    private Transaction buildTransaction(ResultSet rs) throws SQLException {
        Transaction tx = new Transaction(
                rs.getString("accountNumber"),
                rs.getTimestamp("txDate").toLocalDateTime(),
                TxType.valueOf(rs.getString("txType")),
                rs.getDouble("amount"),
                rs.getString("description"));
        tx.setTxId(rs.getInt("txId"));
        return tx;
    }
}