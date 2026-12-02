package view;

import controller.AccountController;
import model.Account;
import model.BankingException;
import model.Customer;
import model.Transaction;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.format.DateTimeFormatter;
import java.util.List;

// The main screen. It lists the customer's accounts, takes deposits and
// withdrawals, and shows the history of the selected account
public class AccountView {

    // Button colours for money and inteface
    private static final String PRIMARY = "#123A6B";
    private static final String ACCENT = "#F4A62A";
    private static final String PAGE_BACKGROUND = "#F3F6FA";
    private static final String MUTED_TEXT = "#5A6B80";

    private static final String PRIMARY_BUTTON =
            "-fx-background-color: " + PRIMARY + ";"
                    + "-fx-text-fill: white;"
                    + "-fx-font-weight: bold;"
                    + "-fx-padding: 7 16 7 16;"
                    + "-fx-background-radius: 18;";

    private static final String SECTION_LABEL =
            "-fx-font-weight: bold; -fx-text-fill: " + PRIMARY + ";";

    // The balance design
    private static final String BALANCE_PILL =
            "-fx-background-color: " + ACCENT + ";"
                    + "-fx-text-fill: " + PRIMARY + ";"
                    + "-fx-font-size: 17px;"
                    + "-fx-font-weight: bold;"
                    + "-fx-padding: 9 22 9 22;"
                    + "-fx-background-radius: 20;";

    private Stage stage;
    private Customer customer;

    private AccountController accountController;

    private TableView<Account> accountTable;
    private TableView<Transaction> transactionTable;
    private TextField amountField;
    private Label messageLabel;
    private Label balanceLabel;
    private Label balanceCaption;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public AccountView(Stage stage, Customer customer) {
        this.stage = stage;
        this.customer = customer;
        this.accountController = new AccountController();
    }

    public void show() {

        Label heading = new Label("Welcome, " + customer.getFullName());
        heading.setStyle("-fx-font-size: 19px; -fx-font-weight: bold;"
                + "-fx-text-fill: " + PRIMARY + ";");

        Label subHeading = new Label("Customer number " + customer.getCustomerId());
        subHeading.setStyle("-fx-text-fill: " + MUTED_TEXT + ";");

        // The balance of whichever account is selected
        balanceCaption = new Label("");
        balanceCaption.setStyle("-fx-font-size: 12px; -fx-text-fill: " + MUTED_TEXT + ";");

        balanceLabel = new Label("");
        balanceLabel.setStyle(BALANCE_PILL);

        VBox balanceBox = new VBox(4);
        balanceBox.setAlignment(Pos.CENTER_RIGHT);
        balanceBox.getChildren().add(balanceCaption);
        balanceBox.getChildren().add(balanceLabel);

        VBox nameBlock = new VBox(3);
        nameBlock.getChildren().add(heading);
        nameBlock.getChildren().add(subHeading);

        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topBar = new HBox(12);
        topBar.setAlignment(Pos.CENTER_LEFT);
        topBar.getChildren().add(nameBlock);
        topBar.getChildren().add(spacer);
        topBar.getChildren().add(balanceBox);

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

        depositButton.setStyle(PRIMARY_BUTTON);
        withdrawButton.setStyle(PRIMARY_BUTTON);
        openAccountButton.setStyle(PRIMARY_BUTTON);
        interestButton.setStyle(PRIMARY_BUTTON);

        messageLabel = new Label("");

        Label accountsLabel = new Label("Your accounts");
        accountsLabel.setStyle(SECTION_LABEL);

        Label historyLabel = new Label("Transaction history");
        historyLabel.setStyle(SECTION_LABEL);

        HBox actions = new HBox(10);
        actions.setAlignment(Pos.CENTER_LEFT);
        actions.setPadding(new Insets(10, 0, 10, 0));
        actions.getChildren().add(new Label("Amount"));
        actions.getChildren().add(amountField);
        actions.getChildren().add(depositButton);
        actions.getChildren().add(withdrawButton);
        actions.getChildren().add(openAccountButton);
        actions.getChildren().add(interestButton);
        actions.getChildren().add(logoutButton);

        VBox centre = new VBox(10);
        centre.getChildren().add(accountsLabel);
        centre.getChildren().add(accountTable);
        centre.getChildren().add(actions);
        centre.getChildren().add(historyLabel);
        centre.getChildren().add(transactionTable);
        centre.getChildren().add(messageLabel);

        BorderPane layout = new BorderPane();
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: " + PAGE_BACKGROUND + ";");
        layout.setTop(topBar);
        layout.setCenter(centre);
        BorderPane.setMargin(centre, new Insets(18, 0, 0, 0));

        depositButton.setOnAction(event -> handleDeposit());
        withdrawButton.setOnAction(event -> handleWithdraw());
        openAccountButton.setOnAction(event -> handleOpenAccount());
        interestButton.setOnAction(event -> handleInterest());
        logoutButton.setOnAction(event -> handleLogout());

        accountTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldAccount, newAccount) -> refreshTransactions(newAccount));

        stage.setScene(new Scene(layout, 880, 640));
        refreshAccounts();
    }

    // Builds the accounts table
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

    // transaction history table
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

    // Asks the controller for the accounts and fills the table
    private void refreshAccounts() {

        // Remember which account was selected before the table is reloaded
        String wasSelected = null;
        Account selected = accountTable.getSelectionModel().getSelectedItem();
        if (selected != null) {
            wasSelected = selected.getAccountNumber();
        }

        try {
            List<Account> accounts = accountController.getAccounts(customer.getCustomerId());
            accountTable.setItems(FXCollections.observableArrayList(accounts));

            if (accounts.isEmpty()) {
                transactionTable.setItems(FXCollections.observableArrayList());
                balanceCaption.setText("");
                balanceLabel.setText("");
                setMessage("You have no accounts yet. Use Open another account to start.", false);
                return;
            }

            // Put the selection back on the same account, so a deposit does not
            // jump the screen to the first account in the list
            boolean found = false;
            for (Account account : accounts) {
                if (account.getAccountNumber().equals(wasSelected)) {
                    accountTable.getSelectionModel().select(account);
                    found = true;
                    break;
                }
            }

            if (!found) {
                accountTable.getSelectionModel().selectFirst();
            }

        } catch (BankingException e) {
            setMessage(e.getMessage(), true);
        }
    }

    // Asks the controller for the history of the selected account and shows
    // that account's balance at the top of the screen.
    private void refreshTransactions(Account account) {
        if (account == null) {
            transactionTable.setItems(FXCollections.observableArrayList());
            balanceCaption.setText("");
            balanceLabel.setText("");
            return;
        }

        balanceCaption.setText(account.getAccountType() + " account "
                + account.getAccountNumber());
        balanceLabel.setText("BWP " + String.format("%.2f", account.getBalance()));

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
            setMessage("Monthly interest paid to " + posted.size()
                    + " interest bearing account(s). Cheque accounts were skipped.", false);
            refreshAccounts();
        } catch (BankingException e) {
            setMessage(e.getMessage(), true);
        }
    }

    private void handleLogout() {
        LoginView loginView = new LoginView(stage);
        loginView.show();
    }

    // Turns the typed text into a number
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
