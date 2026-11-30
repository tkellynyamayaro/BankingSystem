import controller.AccountController;
import controller.LoginController;
import dao.CustomerDAO;
import dao.DatabaseConnection;
import model.Account;
import model.BankingException;
import model.Customer;
import model.Transaction;

import java.util.List;

/**
 * Part B, Section 8: Module Integration and Testing.
 *
 * These tests run the whole system from end to end. Each one follows the
 * same path the GUI follows when a button is pressed:
 *
 *     View  ->  Controller  ->  Core model  ->  Data access object  ->  Database
 *
 * The views themselves are not started, because a screen cannot be clicked
 * by a test. Instead each test calls exactly the controller method that the
 * button handler in the view calls, so everything below the button is tested.
 *
 * Run it from IntelliJ: right-click the file -> Run 'IntegrationTest.main()'
 */
public class IntegrationTest {

    private static final String CUSTOMER_ID = "CUST001";
    private static final String PIN = "1234";

    private static int passed = 0;
    private static int failed = 0;

    private static LoginController loginController;
    private static AccountController accountController;

    public static void main(String[] args) throws Exception {

        System.out.println("===========================================================");
        System.out.println(" The Banking System - Integration Test");
        System.out.println(" Part B, Section 8: Module Integration and Testing");
        System.out.println("===========================================================");

        testFullUserFlow();
        testSavingsRefusesWithdrawal();
        testInvestmentMinimumOpeningDeposit();
        testMonthlyInterestRun();
        testCrudOperations();

        System.out.println();
        System.out.println("-----------------------------------------------------------");
        System.out.println(" CHECKS PASSED: " + passed + "    CHECKS FAILED: " + failed);
        System.out.println("-----------------------------------------------------------");

        if (failed > 0) {
            System.exit(1);
        }
    }

    /**
     * Drops and recreates the three tables before every test, so that no test
     * can be affected by one that ran before it. The schema script also inserts
     * the ten sample customers, so every test has someone to sign in as.
     */
    private static void setUp() throws Exception {
        DatabaseConnection.createSchema();
        loginController = new LoginController();
        accountController = new AccountController();
    }

    // ----------------------------------------------------------------
    // TEST 1: the full user flow asked for in the assignment brief
    // ----------------------------------------------------------------
    private static void testFullUserFlow() throws Exception {

        heading("TEST 1: Full flow - sign in, open an account, deposit, check the database");
        setUp();

        // 1. The user signs in. LoginView calls this exact method.
        Customer customer = loginController.authenticate(CUSTOMER_ID, PIN);
        check("the customer is signed in", customer != null);
        check("the name read back is Thabo Moeng", "Thabo Moeng".equals(customer.getFullName()));

        // 2. The user opens a Savings account. OpenAccountView calls this.
        Account savings = accountController.openAccount(
                CUSTOMER_ID, "Savings", "Gaborone Main", 1000.00, null, null);
        check("a Savings account was opened as " + savings.getAccountNumber(),
                "Savings".equals(savings.getAccountType()));

        // 3. The user deposits. AccountView calls this.
        accountController.deposit(savings, 500.00);

        // 4. The balance must now be correct IN THE DATABASE, not just in memory.
        Account fromDatabase = accountController.getAccount(savings.getAccountNumber());
        check("the balance stored in the database is 1500.00 (1000 + 500), actually "
                        + money(fromDatabase.getBalance()),
                sameMoney(fromDatabase.getBalance(), 1500.00));

        // 5. Both movements must appear in the transaction history.
        List<Transaction> history =
                accountController.getTransactions(savings.getAccountNumber());
        check("the history holds 2 rows (opening deposit and deposit), actually "
                + history.size(), history.size() == 2);
    }

    // ----------------------------------------------------------------
    // TEST 2: a Savings account refuses withdrawals (overriding)
    // ----------------------------------------------------------------
    private static void testSavingsRefusesWithdrawal() throws Exception {

        heading("TEST 2: A Savings account refuses every withdrawal");
        setUp();

        Account savings = accountController.openAccount(
                CUSTOMER_ID, "Savings", "Gaborone Main", 1000.00, null, null);

        String message = null;
        try {
            accountController.withdraw(savings, 100.00);
        } catch (BankingException e) {
            message = e.getMessage();
        }

        check("the withdrawal was refused", message != null);
        check("the message explains why: \"" + message + "\"",
                message != null && message.contains("not allowed"));

        // The balance in the database must be untouched.
        Account fromDatabase = accountController.getAccount(savings.getAccountNumber());
        check("the stored balance is still 1000.00, actually "
                        + money(fromDatabase.getBalance()),
                sameMoney(fromDatabase.getBalance(), 1000.00));
    }

    // ----------------------------------------------------------------
    // TEST 3: the Investment account opening rule from the scenario
    // ----------------------------------------------------------------
    private static void testInvestmentMinimumOpeningDeposit() throws Exception {

        heading("TEST 3: An Investment account needs BWP 500.00 to open");
        setUp();

        String message = null;
        try {
            accountController.openAccount(
                    CUSTOMER_ID, "Investment", "Gaborone Main", 499.99, null, null);
        } catch (BankingException e) {
            message = e.getMessage();
        }

        check("BWP 499.99 was refused", message != null);
        check("the message names the minimum: \"" + message + "\"",
                message != null && message.contains("500"));

        // With BWP 500.00 it opens normally.
        Account investment = accountController.openAccount(
                CUSTOMER_ID, "Investment", "Gaborone Main", 500.00, null, null);
        check("BWP 500.00 opened an account with balance "
                        + money(investment.getBalance()),
                sameMoney(investment.getBalance(), 500.00));
    }

    // ----------------------------------------------------------------
    // TEST 4: the monthly interest run (polymorphism and the interface)
    // ----------------------------------------------------------------
    private static void testMonthlyInterestRun() throws Exception {

        heading("TEST 4: Interest is 5% on Investment, 0.05% on Savings, nothing on Cheque");
        setUp();

        Account savings = accountController.openAccount(
                CUSTOMER_ID, "Savings", "Gaborone Main", 1000.00, null, null);
        Account investment = accountController.openAccount(
                CUSTOMER_ID, "Investment", "Gaborone Main", 1000.00, null, null);
        Account cheque = accountController.openAccount(
                CUSTOMER_ID, "Cheque", "Gaborone Main", 1000.00,
                "Brightside Insurance Brokers", "Plot 145, Gaborone");

        accountController.payMonthlyInterest();

        Account savingsAfter = accountController.getAccount(savings.getAccountNumber());
        Account investmentAfter = accountController.getAccount(investment.getAccountNumber());
        Account chequeAfter = accountController.getAccount(cheque.getAccountNumber());

        check("Savings    1000.00 -> " + money(savingsAfter.getBalance()) + "  (expected 1000.50)",
                sameMoney(savingsAfter.getBalance(), 1000.50));
        check("Investment 1000.00 -> " + money(investmentAfter.getBalance()) + "  (expected 1050.00)",
                sameMoney(investmentAfter.getBalance(), 1050.00));
        check("Cheque     1000.00 -> " + money(chequeAfter.getBalance()) + "  (expected 1000.00)",
                sameMoney(chequeAfter.getBalance(), 1000.00));

        // The Cheque account must not have been given an interest transaction at all.
        List<Transaction> chequeHistory =
                accountController.getTransactions(cheque.getAccountNumber());
        boolean interestFound = false;
        for (Transaction tx : chequeHistory) {
            if (tx.getType().toString().equals("INTEREST")) {
                interestFound = true;
            }
        }
        check("no interest transaction was written against the Cheque account", !interestFound);
    }

    // ----------------------------------------------------------------
    // TEST 5: the data access layer performs all four CRUD operations
    // ----------------------------------------------------------------
    private static void testCrudOperations() throws Exception {

        heading("TEST 5: The data access layer performs all four CRUD operations");
        setUp();

        CustomerDAO customerDAO = new CustomerDAO();

        // CREATE
        customerDAO.insert(new Customer("CUST999", "Test", "Customer",
                "Plot 1, Gaborone", "0000"));
        check("CREATE: the new customer was inserted",
                customerDAO.findById("CUST999") != null);

        // READ
        Customer read = customerDAO.findById(CUSTOMER_ID);
        check("READ: CUST001 reads back with surname "
                        + (read == null ? "(not found)" : read.getSurname()),
                read != null && "Moeng".equals(read.getSurname()));

        // UPDATE
        customerDAO.update(new Customer(CUSTOMER_ID, "Thabo", "Moeng-Smith",
                "Plot 200, Gaborone", PIN));
        check("UPDATE: the surname is now "
                        + customerDAO.findById(CUSTOMER_ID).getSurname(),
                "Moeng-Smith".equals(customerDAO.findById(CUSTOMER_ID).getSurname()));

        // DELETE, which must also remove the customer's accounts because the
        // foreign key is declared ON DELETE CASCADE.
        accountController.openAccount(CUSTOMER_ID, "Savings", "Gaborone Main",
                100.00, null, null);
        customerDAO.delete(CUSTOMER_ID);

        check("DELETE: the customer is gone", customerDAO.findById(CUSTOMER_ID) == null);
        check("DELETE: ON DELETE CASCADE removed their accounts too",
                accountController.getAccounts(CUSTOMER_ID).isEmpty());
    }

    // ----------------------------------------------------------------
    // Small helpers
    // ----------------------------------------------------------------

    private static void heading(String title) {
        System.out.println();
        System.out.println(title);
        System.out.println("-----------------------------------------------------------");
    }

    /** Records one check and prints its outcome. */
    private static void check(String description, boolean condition) {
        if (condition) {
            System.out.println("  PASS   " + description);
            passed = passed + 1;
        } else {
            System.out.println("  FAIL   " + description);
            failed = failed + 1;
        }
    }

    /** Money is held as a double, so it is compared to the nearest thebe. */
    private static boolean sameMoney(double a, double b) {
        return Math.abs(a - b) < 0.001;
    }

    private static String money(double amount) {
        return String.format("%.2f", amount);
    }
}