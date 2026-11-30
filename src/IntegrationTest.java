import controller.AccountController;
import controller.LoginController;
import dao.CustomerDAO;
import dao.DatabaseConnection;
import model.Account;
import model.BankingException;
import model.Customer;
import model.Transaction;

import java.util.List;

// integration testing. Each test follows the path a button press
// follows: controller, then the account object, then the DAO, then the
// database. The screens are not started, because a window cannot be clicked
// by a test, so each test calls the same controller method the button handler
// calls.
public class IntegrationTest {

    private static final String CUSTOMER_ID = "C001";
    private static final String PIN = "1234";

    private static int passed = 0;
    private static int failed = 0;

    private static LoginController loginController;
    private static AccountController accountController;

    public static void main(String[] args) throws Exception {

        System.out.println("The Banking System - Integration Test");
        System.out.println("Part B, Section 8: Module Integration and Testing");

        testFullUserFlow();
        testSavingsRefusesWithdrawal();
        testInvestmentMinimumOpeningDeposit();
        testMonthlyInterestRun();
        testCrudOperations();

        System.out.println();
        System.out.println("Checks passed: " + passed + "    Checks failed: " + failed);

        if (failed > 0) {
            System.exit(1);
        }
    }

    // Drops and recreates the three tables before every test, so no test is
    // affected by one that ran before it. The schema also inserts the ten
    // sample customers
    private static void setUp() throws Exception {
        DatabaseConnection.createSchema();
        loginController = new LoginController();
        accountController = new AccountController();
    }

    // Test 1: the full flow
    private static void testFullUserFlow() throws Exception {

        heading("Test 1: Full flow - sign in, open an account, deposit, check the database");
        setUp();

        // Sign in. LoginView calls this same method
        Customer customer = loginController.authenticate(CUSTOMER_ID, PIN);
        check("the customer is signed in", customer != null);
        check("the name read back is Mike Wheeler", "Mike Wheeler".equals(customer.getFullName()));

        // Open a Savings account. OpenAccountView calls this.
        Account savings = accountController.openAccount(
                CUSTOMER_ID, "Savings", "Gaborone Main", 1000.00, null, null);
        check("a Savings account was opened as " + savings.getAccountNumber(),
                "Savings".equals(savings.getAccountType()));

        // Deposit. AccountView calls this
        accountController.deposit(savings, 500.00);

        // Read the account back out of the database, not from memory
        Account fromDatabase = accountController.getAccount(savings.getAccountNumber());
        check("the balance stored in the database is 1500.00 (1000 + 500), actually "
                        + money(fromDatabase.getBalance()),
                sameMoney(fromDatabase.getBalance(), 1500.00));

        // Both movements must be in the history
        List<Transaction> history =
                accountController.getTransactions(savings.getAccountNumber());
        check("the history holds 2 rows (opening deposit and deposit), actually "
                + history.size(), history.size() == 2);
    }

    // Test 2: a Savings account refuses withdrawals
    private static void testSavingsRefusesWithdrawal() throws Exception {

        heading("Test 2: A Savings account refuses every withdrawal");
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

        // The balance in the database must be untouched
        Account fromDatabase = accountController.getAccount(savings.getAccountNumber());
        check("the stored balance is still 1000.00, actually "
                        + money(fromDatabase.getBalance()),
                sameMoney(fromDatabase.getBalance(), 1000.00));
    }

    // Test 3: the Investment account opening rule
    private static void testInvestmentMinimumOpeningDeposit() throws Exception {

        heading("Test 3: An Investment account needs BWP 500.00 to open");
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

        // With BWP 500.00 it opens normally
        Account investment = accountController.openAccount(
                CUSTOMER_ID, "Investment", "Gaborone Main", 500.00, null, null);
        check("BWP 500.00 opened an account with balance "
                        + money(investment.getBalance()),
                sameMoney(investment.getBalance(), 500.00));
    }

    // Test 4: the monthly interest run
    private static void testMonthlyInterestRun() throws Exception {

        heading("Test 4: Interest is 5% on Investment, 0.05% on Savings, nothing on Cheque");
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

        // The Cheque account must have no interest transaction at all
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

    // Test 5: all four CRUD operations
    private static void testCrudOperations() throws Exception {

        heading("Test 5: The data access layer performs all four CRUD operations");
        setUp();

        CustomerDAO customerDAO = new CustomerDAO();

        // Create.
        customerDAO.insert(new Customer("C999", "Test", "Customer",
                "Plot 1, Gaborone", "0000"));
        check("Create: the new customer was inserted",
                customerDAO.findById("C999") != null);

        // Read.
        Customer read = customerDAO.findById(CUSTOMER_ID);
        check("Read: C001 reads back with surname "
                        + (read == null ? "(not found)" : read.getSurname()),
                read != null && "Wheeler".equals(read.getSurname()));

        // Update. This is done on the test customer, not on C001, so that the
        // demonstration login is still there after the tests have run
        customerDAO.update(new Customer("C999", "Test", "Customer-Smith",
                "Plot 200, Gaborone", "0000"));
        check("Update: the surname is now "
                        + customerDAO.findById("C999").getSurname(),
                "Customer-Smith".equals(customerDAO.findById("C999").getSurname()));

        // Delete, which must also remove the accounts, because the foreign
        // key is ON DELETE CASCADE
        accountController.openAccount("C999", "Savings", "Gaborone Main",
                100.00, null, null);
        customerDAO.delete("C999");

        check("Delete: the customer is gone", customerDAO.findById("C999") == null);
        check("Delete: ON DELETE CASCADE removed their accounts too",
                accountController.getAccounts("C999").isEmpty());
    }

    // Helpers.

    private static void heading(String title) {
        System.out.println();
        System.out.println(title);
    }

    // Records one check and prints the outcome
    private static void check(String description, boolean condition) {
        if (condition) {
            System.out.println("  PASS   " + description);
            passed = passed + 1;
        } else {
            System.out.println("  FAIL   " + description);
            failed = failed + 1;
        }
    }

    // Money is a double, so compare to the nearest thebe
    private static boolean sameMoney(double a, double b) {
        return Math.abs(a - b) < 0.001;
    }

    private static String money(double amount) {
        return String.format("%.2f", amount);
    }
}