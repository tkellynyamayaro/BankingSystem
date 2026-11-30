package view;

import controller.AccountController;
import model.Account;
import model.BankingException;
import model.Customer;
import model.Transaction;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * BOUNDARY CLASS: the main account screen.
 *
 * It lists the customer's accounts, lets them deposit and withdraw, and
 * shows the transaction history of whichever account is selected.
 *
 * It holds no business logic. It does not know that a Savings account
 * refuses withdrawals or that an Investment account pays 5%. When the
 * user presses a button it calls the controller and displays whatever
 * comes back, including the refusal messages.
 */
public class AccountView {

    private Stage stage;
    private Customer customer;

    private AccountController accountController;

    private TableView<Account> accountTable;
    private TableView<Transaction> transactionTable;
    private TextField amountField;
    private Label messageLabel;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public AccountView(Stage stage, Customer customer) {
        this.stage = stage;
        this.customer = customer;
        this.accountController = new AccountController();
    }

    public void show() {

        Label heading = new Label("Welcome, " + customer.getFullName());
        heading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label subHeading = new Label("Customer number " + customer.getCustomerId());

        accountTable = buildAccountTable();
        transactionTable = buildTransactionTable();

        amountField = new TextField();
        amountField.setPromptText("amount in BWP");
        amountField.setPrefWidth(140);

        Button depositButton = new Button("Deposit");
        Button withdrawButton = new Button("Withdraw");
        Button openAccountButton = new Button("Open another account");
        Button interestButton = new Button("Run monthly interest");
        Button logoutButton = new Button("Sign out");

        messageLabel = new Label("");

        HBox actions = new HBox(10);
        actions.setPadding(new Insets(10, 0, 10, 0));
        actions.getChildren().add(new Label("Amount"));
        actions.getChildren().add(amountField);
        actions.getChildren().add(depositButton);
        actions.getChildren().add(withdrawButton);
        actions.getChildren().add(openAccountButton);
        actions.getChildren().add(interestButton);
        actions.getChildren().add(logoutButton);

        VBox centre = new VBox(10);
        centre.getChildren().add(new Label("Your accounts"));
        centre.getChildren().add(accountTable);
        centre.getChildren().add(actions);
        centre.getChildren().add(new Label("Transaction history of the selected account"));
        centre.getChildren().add(transactionTable);
        centre.getChildren().add(messageLabel);

        VBox top = new VBox(4);
        top.getChildren().add(heading);
        top.getChildren().add(subHeading);

        BorderPane layout = new BorderPane();
        layout.setPadding(new Insets(20));
        layout.setTop(top);
        layout.setCenter(centre);
        BorderPane.setMargin(centre, new Insets(15, 0, 0, 0));

        depositButton.setOnAction(event -> handleDeposit());
        withdrawButton.setOnAction(event -> handleWithdraw());
        openAccountButton.setOnAction(event -> handleOpenAccount());
        interestButton.setOnAction(event -> handleInterest());
        logoutButton.setOnAction(event -> handleLogout());

        accountTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldAccount, newAccount) -> refreshTransactions(newAccount));

        stage.setScene(new Scene(layout, 820, 620));
        refreshAccounts();
    }

    /** Builds the table that lists the customer's accounts. */
    private TableView<Account> buildAccountTable() {

        TableView<Account> table = new TableView<Account>();
        table.setPrefHeight(180);

        TableColumn<Account, String> numberColumn = new TableColumn<Account, String>("Account number");
        numberColumn.setPrefWidth(160);
        numberColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getAccountNumber()));

        TableColumn<Account, String> typeColumn = new TableColumn<Account, String>("Type");
        typeColumn.setPrefWidth(140);
        typeColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getAccountType()));

        TableColumn<Account, String> branchColumn = new TableColumn<Account, String>("Branch");
        branchColumn.setPrefWidth(160);
        branchColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getBranch()));

        TableColumn<Account, String> balanceColumn = new TableColumn<Account, String>("Balance (BWP)");
        balanceColumn.setPrefWidth(160);
        balanceColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(String.format("%.2f", cell.getValue().getBalance())));

        table.getColumns().add(numberColumn);
        table.getColumns().add(typeColumn);
        table.getColumns().add(branchColumn);
        table.getColumns().add(balanceColumn);

        return table;
    }

    /** Builds the table that shows the transaction history. */
    private TableView<Transaction> buildTransactionTable() {

        TableView<Transaction> table = new TableView<Transaction>();
        table.setPrefHeight(200);

        TableColumn<Transaction, String> dateColumn = new TableColumn<Transaction, String>("Date");
        dateColumn.setPrefWidth(180);
        dateColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getTxDate().format(DATE_FORMAT)));

        TableColumn<Transaction, String> typeColumn = new TableColumn<Transaction, String>("Type");
        typeColumn.setPrefWidth(140);
        typeColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getType().toString()));

        TableColumn<Transaction, String> amountColumn = new TableColumn<Transaction, String>("Amount (BWP)");
        amountColumn.setPrefWidth(160);
        amountColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(String.format("%.2f", cell.getValue().getAmount())));

        TableColumn<Transaction, String> descriptionColumn = new TableColumn<Transaction, String>("Description");
        descriptionColumn.setPrefWidth(260);
        descriptionColumn.setCellValueFactory(cell ->
                new SimpleStringProperty(cell.getValue().getDescription()));

        table.getColumns().add(dateColumn);
        table.getColumns().add(typeColumn);
        table.getColumns().add(amountColumn);
        table.getColumns().add(descriptionColumn);

        return table;
    }

    /** Asks the controller for the accounts and puts them in the table. */
    private void refreshAccounts() {
        try {
            List<Account> accounts = accountController.getAccounts(customer.getCustomerId());
            accountTable.setItems(FXCollections.observableArrayList(accounts));

            if (!accounts.isEmpty()) {
                accountTable.getSelectionModel().selectFirst();
            } else {
                transactionTable.setItems(FXCollections.observableArrayList());
                setMessage("You have no accounts yet. Use Open another account to start.", false);
            }

        } catch (BankingException e) {
            setMessage(e.getMessage(), true);
        }
    }

    /** Asks the controller for the history of the selected account. */
    private void refreshTransactions(Account account) {
        if (account == null) {
            transactionTable.setItems(FXCollections.observableArrayList());
            return;
        }
        try {
            List<Transaction> list = accountController.getTransactions(account.getAccountNumber());
            transactionTable.setItems(FXCollections.observableArrayList(list));
        } catch (BankingException e) {
            setMessage(e.getMessage(), true);
        }
    }

    private void handleDeposit() {
        Account selected = accountTable.getSelectionModel().getSelectedItem();
        try {
            double amount = readAmount();
            accountController.deposit(selected, amount);
            setMessage("Deposit of BWP " + String.format("%.2f", amount) + " was successful.", false);
            amountField.clear();
            refreshAccounts();
        } catch (BankingException e) {
            setMessage(e.getMessage(), true);
        }
    }

    private void handleWithdraw() {
        Account selected = accountTable.getSelectionModel().getSelectedItem();
        try {
            double amount = readAmount();
            accountController.withdraw(selected, amount);
            setMessage("Withdrawal of BWP " + String.format("%.2f", amount) + " was successful.", false);
            amountField.clear();
            refreshAccounts();
        } catch (BankingException e) {
            setMessage(e.getMessage(), true);
        }
    }

    private void handleOpenAccount() {
        OpenAccountView openAccountView = new OpenAccountView(stage, customer);
        openAccountView.show();
    }

    private void handleInterest() {
        try {
            List<Transaction> posted = accountController.payMonthlyInterest();
            LoginView.showAlert(Alert.AlertType.INFORMATION, "Monthly interest",
                    "Interest was paid to " + posted.size() + " interest bearing account(s). "
                            + "Cheque accounts were skipped.");
            refreshAccounts();
        } catch (BankingException e) {
            setMessage(e.getMessage(), true);
        }
    }

    private void handleLogout() {
        LoginView loginView = new LoginView(stage);
        loginView.show();
    }

    /**
     * Reads the amount the user typed. Turning text into a number is a
     * screen job, so it belongs here. Deciding whether the amount is
     * allowed is a rule, so that stays in the core model.
     */
    private double readAmount() throws BankingException {
        String text = amountField.getText();
        if (text == null || text.trim().length() == 0) {
            throw new BankingException("Please enter an amount.");
        }
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new BankingException("The amount must be a number, for example 250.00");
        }
    }

    private void setMessage(String message, boolean isError) {
        if (isError) {
            messageLabel.setStyle("-fx-text-fill: #A6262E;");
        } else {
            messageLabel.setStyle("-fx-text-fill: #1F7A4D;");
        }
        messageLabel.setText(message);
    }
}