package dao;

import model.Transaction;
import model.TransactionType;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

// All the SQL for the Transactions table. Every deposit, withdrawal and
// interest payment is written here, and this is what the history screen reads

public class TransactionDAO {

    // Writes a new transaction row. The database allocates txId, which is
    // read back onto the object afterwards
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

    // Returns the history of one account, newest first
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

    // Returns every transaction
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

    // Corrects the description of a transaction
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

    // Removes one transaction row
    public void delete(int txId) throws SQLException {
        String sql = "DELETE FROM Transactions WHERE txId = ?";

        Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setInt(1, txId);
        ps.executeUpdate();

        ps.close();
        con.close();
    }

    // Builds a Transaction out of the current row
    private Transaction buildTransaction(ResultSet rs) throws SQLException {
        Transaction tx = new Transaction(
                rs.getString("accountNumber"),
                rs.getTimestamp("txDate").toLocalDateTime(),
                TransactionType.valueOf(rs.getString("txType")),
                rs.getDouble("amount"),
                rs.getString("description"));
        tx.setTxId(rs.getInt("txId"));
        return tx;
    }
}