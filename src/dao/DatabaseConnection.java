package dao;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Opens the connection to the database.
 *
 * The driver is loaded, the connection is made with DriverManager and the
 * schema is created the first time the application runs, so that the tutor
 * can run the project without setting up a database by hand.
 */
public class DatabaseConnection {

    private static final String DRIVER = "org.h2.Driver";
    private static final String URL = "jdbc:h2:./bankingsystem";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    private static final String SCHEMA_FILE = "schema.sql";

    /** Opens a connection to the database. */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DRIVER);
        } catch (ClassNotFoundException e) {
            throw new SQLException("The H2 JDBC driver was not found on the classpath.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /**
     * Reads database/schema.sql and runs every statement in it.
     * This drops and recreates the three tables, so it is called once
     * when the application starts and by the integration test.
     */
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

    /**
     * Creates the schema only if the tables are not there yet, so that
     * data is not wiped every time the application is started.
     * The check uses the database metadata, which is the data about
     * the data held by the DBMS itself.
     */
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

    /** Strips the -- comment lines out of a statement read from the script. */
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