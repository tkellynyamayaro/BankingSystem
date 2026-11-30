package dao;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

// Opens the connection to the database and creates the tables the first time
// the application runs, so the project works on a fresh copy
public class DatabaseConnection {

    private static final String DRIVER = "org.h2.Driver";
    private static final String URL = "jdbc:h2:./bankingsystem";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    private static final String SCHEMA_FILE = "schema.sql";

    // Opens a connection.
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("The H2 JDBC driver was not found on the classpath.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Reads schema.sql and runs every statement in it. This drops and
    // recreates the three tables
    public static void createSchema() throws SQLException {
        String script;
        try {
            script = new String(Files.readAllBytes(Paths.get(SCHEMA_FILE)));
        } catch (IOException e) {
            throw new SQLException("Could not read " + SCHEMA_FILE, e);
        }

        Connection con = getConnection();
        Statement st = con.createStatement();

        String[] statements = script.split(";");
        for (String sql : statements) {
            String trimmed = removeComments(sql).trim();
            if (trimmed.length() > 0) {
                st.execute(trimmed);
            }
        }

        st.close();
        con.close();
    }

    // Creates the tables only if they are not there yet, so the data is not
    // wiped on every start. The check asks the database for its own metadata
    public static void createSchemaIfMissing() throws SQLException {
        Connection con = getConnection();
        java.sql.DatabaseMetaData meta = con.getMetaData();
        java.sql.ResultSet tables = meta.getTables(null, null, "CUSTOMERS", null);
        boolean exists = tables.next();

        tables.close();
        con.close();

        if (!exists) {
            createSchema();
        }
    }

    // Strips the -- comment lines out of a statement from the script
    private static String removeComments(String sql) {
        StringBuilder sb = new StringBuilder();
        String[] lines = sql.split("\n");
        for (String line : lines) {
            if (!line.trim().startsWith("--")) {
                sb.append(line).append("\n");
            }
        }
        return sb.toString();
    }
}