package dao;

import model.Customer;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

// All the SQL for the Customers tabl, insert, findById, findAll, update and delete

public class CustomerDAO {

    // Writes a new customer row
    public void insert(Customer customer) throws SQLException {
        String sql = "INSERT INTO Customers (customerId, firstName, surname, address, pin) "
                + "VALUES (?, ?, ?, ?, ?)";

        Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, customer.getCustomerId());
        ps.setString(2, customer.getFirstName());
        ps.setString(3, customer.getSurname());
        ps.setString(4, customer.getAddress());
        ps.setString(5, customer.getPin());
        ps.executeUpdate();

        ps.close();
        con.close();
    }

    // Finds one customer by the primary key, or returns null
    public Customer findById(String customerId) throws SQLException {
        String sql = "SELECT customerId, firstName, surname, address, pin "
                + "FROM Customers WHERE customerId = ?";

        Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, customerId);
        ResultSet rs = ps.executeQuery();

        Customer customer = null;
        if (rs.next()) {
            customer = buildCustomer(rs);
        }

        rs.close();
        ps.close();
        con.close();
        return customer;
    }

    // Returns every customer
    public List<Customer> findAll() throws SQLException {
        String sql = "SELECT customerId, firstName, surname, address, pin "
                + "FROM Customers ORDER BY surname";

        Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();

        List<Customer> customers = new ArrayList<Customer>();
        while (rs.next()) {
            customers.add(buildCustomer(rs));
        }

        rs.close();
        ps.close();
        con.close();
        return customers;
    }

    // Saves changes to an existing customer
    public void update(Customer customer) throws SQLException {
        String sql = "UPDATE Customers SET firstName = ?, surname = ?, address = ?, pin = ? "
                + "WHERE customerId = ?";

        Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);

        ps.setString(1, customer.getFirstName());
        ps.setString(2, customer.getSurname());
        ps.setString(3, customer.getAddress());
        ps.setString(4, customer.getPin());
        ps.setString(5, customer.getCustomerId());
        ps.executeUpdate();

        ps.close();
        con.close();
    }

    // Removes a customer. The foreign keys are ON DELETE CASCADE, so their accounts
    // and transactions go with them
    public void delete(String customerId) throws SQLException {
        String sql = "DELETE FROM Customers WHERE customerId = ?";

        Connection con = DatabaseConnection.getConnection();
        PreparedStatement ps = con.prepareStatement(sql);
        ps.setString(1, customerId);
        ps.executeUpdate();

        ps.close();
        con.close();
    }

    // Builds a Customer out of the current row
    private Customer buildCustomer(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getString("customerId"),
                rs.getString("firstName"),
                rs.getString("surname"),
                rs.getString("address"),
                rs.getString("pin"));
    }
}