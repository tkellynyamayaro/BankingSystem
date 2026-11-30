package view;

import controller.AccountController;
import model.Account;
import model.BankingException;
import model.Customer;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * BOUNDARY CLASS: the Open Account screen.
 *
 * It collects the account type, the branch, the opening deposit and, for a
 * Cheque account, the employer details. The employer fields are only shown
 * when Cheque is chosen, which is a presentation decision and so belongs here.
 *
 * The rules themselves stay in the controller and the core model: this screen
 * does not know that an Investment account needs BWP 500.00 to open. It simply
 * displays the message the controller returns if the rule is broken.
 */
public class OpenAccountView {

    private Stage stage;
    private Customer customer;
    private AccountController accountController;

    private ComboBox<String> typeBox;
    private TextField branchField;
    private TextField openingAmountField;
    private TextField employerNameField;
    private TextField employerAddressField;
    private Label employerNameLabel;
    private Label employerAddressLabel;
    private Label messageLabel;

    public OpenAccountView(Stage stage, Customer customer) {
        this.stage = stage;
        this.customer = customer;
        this.accountController = new AccountController();
    }

    public void show() {

        Label heading = new Label("Open a new account");
        heading.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        Label subHeading = new Label("For " + customer.getFullName()
                + "  (" + customer.getCustomerId() + ")");

        typeBox = new ComboBox<String>();
        typeBox.getItems().add("Savings");
        typeBox.getItems().add("Investment");
        typeBox.getItems().add("Cheque");
        typeBox.setValue("Savings");
        typeBox.setPrefWidth(220);

        branchField = new TextField("Gaborone Main");
        branchField.setPrefWidth(220);

        openingAmountField = new TextField("0.00");
        openingAmountField.setPrefWidth(220);

        employerNameField = new TextField();
        employerNameField.setPrefWidth(220);
        employerAddressField = new TextField();
        employerAddressField.setPrefWidth(220);

        employerNameLabel = new Label("Employer name");
        employerAddressLabel = new Label("Employer address");

        messageLabel = new Label("");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("Account type"), 0, 0);
        form.add(typeBox, 1, 0);
        form.add(new Label("Branch"), 0, 1);
        form.add(branchField, 1, 1);
        form.add(new Label("Opening deposit (BWP)"), 0, 2);
        form.add(openingAmountField, 1, 2);
        form.add(employerNameLabel, 0, 3);
        form.add(employerNameField, 1, 3);
        form.add(employerAddressLabel, 0, 4);
        form.add(employerAddressField, 1, 4);

        Button openButton = new Button("Open account");
        Button backButton = new Button("Back to my accounts");

        HBox buttons = new HBox(10);
        buttons.getChildren().add(openButton);
        buttons.getChildren().add(backButton);

        Label note = new Label("An Investment account requires an opening deposit of BWP 500.00. "
                + "A Cheque account is only for a person who is working.");
        note.setWrapText(true);
        note.setStyle("-fx-text-fill: #5A6472;");

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(30));
        layout.getChildren().add(heading);
        layout.getChildren().add(subHeading);
        layout.getChildren().add(form);
        layout.getChildren().add(note);
        layout.getChildren().add(buttons);
        layout.getChildren().add(messageLabel);

        typeBox.setOnAction(event -> showEmployerFields());
        openButton.setOnAction(event -> handleOpen());
        backButton.setOnAction(event -> goBack());

        stage.setScene(new Scene(layout, 620, 480));
        showEmployerFields();
    }

    /** Employer details are only needed for a Cheque account. */
    private void showEmployerFields() {
        boolean isCheque = "Cheque".equals(typeBox.getValue());
        employerNameLabel.setVisible(isCheque);
        employerNameField.setVisible(isCheque);
        employerAddressLabel.setVisible(isCheque);
        employerAddressField.setVisible(isCheque);
    }

    private void handleOpen() {
        try {
            double openingAmount = readOpeningAmount();

            Account account = accountController.openAccount(
                    customer.getCustomerId(),
                    typeBox.getValue(),
                    branchField.getText(),
                    openingAmount,
                    employerNameField.getText(),
                    employerAddressField.getText());

            LoginView.showAlert(Alert.AlertType.INFORMATION, "Account opened",
                    "Your " + account.getAccountType() + " account "
                            + account.getAccountNumber() + " has been opened.");

            goBack();

        } catch (BankingException e) {
            messageLabel.setStyle("-fx-text-fill: #A6262E;");
            messageLabel.setText(e.getMessage());
        }
    }

    private double readOpeningAmount() throws BankingException {
        String text = openingAmountField.getText();
        if (text == null || text.trim().length() == 0) {
            return 0.0;
        }
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new BankingException("The opening deposit must be a number, for example 500.00");
        }
    }

    private void goBack() {
        AccountView accountView = new AccountView(stage, customer);
        accountView.show();
    }
}