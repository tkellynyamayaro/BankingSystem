package view;

import controller.LoginController;
import model.BankingException;
import model.Customer;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

// The login screen. It collects the customer number and PIN, hands them to
// LoginController and displays whatever comes back
public class LoginView {

    private static final String PRIMARY = "#123A6B";

    // Text colours that stay readable on the blue.
    private static final String ON_BLUE = "#DCE6F5";
    private static final String ON_BLUE_ERROR = "#FFB3AB";
    private static final String ON_BLUE_OK = "#A8E6C0";


    private static final String SIGN_IN_BUTTON =
            "-fx-background-color: white;"
                    + "-fx-text-fill: " + PRIMARY + ";"
                    + "-fx-font-weight: bold;"
                    + "-fx-font-size: 14px;"
                    + "-fx-padding: 9 34 9 34;"
                    + "-fx-background-radius: 6;";


    private static final String QUIET_BUTTON =
            "-fx-background-color: transparent;"
                    + "-fx-text-fill: " + ON_BLUE + ";"
                    + "-fx-underline: true;"
                    + "-fx-padding: 4 0 4 0;";

    private Stage stage;
    private LoginController loginController;

    private TextField customerIdField;
    private PasswordField pinField;
    private Label messageLabel;

    private TextField firstNameField;
    private TextField surnameField;
    private TextField addressField;
    private PasswordField newPinField;
    private Label registerMessageLabel;

    public LoginView(Stage stage) {
        this.stage = stage;
        this.loginController = new LoginController();
    }

    // Builds the screen and puts it on the stage
    public void show() {

        Label heading = new Label("KELLY BANK");
        heading.setStyle("-fx-font-size: 30px; -fx-font-weight: bold;"
                + "-fx-text-fill: white;");

        Label subHeading = new Label("Please sign in to your accounts");
        subHeading.setStyle("-fx-text-fill: " + ON_BLUE + ";");

        Label customerIdLabel = new Label("Customer number");
        customerIdLabel.setStyle("-fx-text-fill: " + ON_BLUE + ";");

        Label pinLabel = new Label("PIN");
        pinLabel.setStyle("-fx-text-fill: " + ON_BLUE + ";");

        customerIdField = new TextField();
        customerIdField.setPromptText("C001");
        customerIdField.setPrefWidth(190);

        pinField = new PasswordField();
        pinField.setPromptText("your PIN");
        pinField.setPrefWidth(190);

        Button loginButton = new Button("Sign in");
        loginButton.setStyle(SIGN_IN_BUTTON);

        Button registerButton = new Button("New customer");
        registerButton.setStyle(QUIET_BUTTON);


        messageLabel = new Label("");
        messageLabel.setStyle("-fx-text-fill: " + ON_BLUE_ERROR + ";"
                + "-fx-font-weight: bold;");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.setAlignment(Pos.CENTER);
        form.add(customerIdLabel, 0, 0);
        form.add(customerIdField, 1, 0);
        form.add(pinLabel, 0, 1);
        form.add(pinField, 1, 1);

        VBox layout = new VBox(16);
        layout.setPadding(new Insets(30));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: " + PRIMARY + ";");
        layout.getChildren().add(heading);
        layout.getChildren().add(subHeading);
        layout.getChildren().add(form);
        layout.getChildren().add(loginButton);
        layout.getChildren().add(registerButton);
        layout.getChildren().add(messageLabel);

        loginButton.setOnAction(event -> handleLogin());
        registerButton.setOnAction(event -> showRegister());

        stage.setScene(new Scene(layout, 520, 400));
    }

    // The registration form
    public void showRegister() {

        Label heading = new Label("KELLY BANK");
        heading.setStyle("-fx-font-size: 30px; -fx-font-weight: bold;"
                + "-fx-text-fill: white;");

        Label subHeading = new Label("Open your first account with us");
        subHeading.setStyle("-fx-text-fill: " + ON_BLUE + ";");

        Label firstNameLabel = new Label("First name");
        firstNameLabel.setStyle("-fx-text-fill: " + ON_BLUE + ";");

        Label surnameLabel = new Label("Surname");
        surnameLabel.setStyle("-fx-text-fill: " + ON_BLUE + ";");

        Label addressLabel = new Label("Address");
        addressLabel.setStyle("-fx-text-fill: " + ON_BLUE + ";");

        Label newPinLabel = new Label("Choose a PIN");
        newPinLabel.setStyle("-fx-text-fill: " + ON_BLUE + ";");

        firstNameField = new TextField();
        firstNameField.setPrefWidth(220);

        surnameField = new TextField();
        surnameField.setPrefWidth(220);

        addressField = new TextField();
        addressField.setPrefWidth(220);

        newPinField = new PasswordField();
        newPinField.setPromptText("at least 4 digits");
        newPinField.setPrefWidth(220);

        Button createButton = new Button("Create customer");
        createButton.setStyle(SIGN_IN_BUTTON);

        Button backButton = new Button("Back to sign in");
        backButton.setStyle(QUIET_BUTTON);

        registerMessageLabel = new Label("");
        registerMessageLabel.setStyle("-fx-text-fill: " + ON_BLUE_ERROR + ";"
                + "-fx-font-weight: bold;");

        GridPane form = new GridPane();
        form.setHgap(12);
        form.setVgap(12);
        form.setAlignment(Pos.CENTER);
        form.add(firstNameLabel, 0, 0);
        form.add(firstNameField, 1, 0);
        form.add(surnameLabel, 0, 1);
        form.add(surnameField, 1, 1);
        form.add(addressLabel, 0, 2);
        form.add(addressField, 1, 2);
        form.add(newPinLabel, 0, 3);
        form.add(newPinField, 1, 3);

        HBox buttons = new HBox(14);
        buttons.setAlignment(Pos.CENTER);
        buttons.getChildren().add(createButton);
        buttons.getChildren().add(backButton);

        VBox layout = new VBox(16);
        layout.setPadding(new Insets(30));
        layout.setAlignment(Pos.CENTER);
        layout.setStyle("-fx-background-color: " + PRIMARY + ";");
        layout.getChildren().add(heading);
        layout.getChildren().add(subHeading);
        layout.getChildren().add(form);
        layout.getChildren().add(buttons);
        layout.getChildren().add(registerMessageLabel);

        createButton.setOnAction(event -> handleRegister());
        backButton.setOnAction(event -> show());

        stage.setScene(new Scene(layout, 520, 460));
    }

    // Passes the input to the controller then either moves to the next
    // screen or shows the message that came back
    private void handleLogin() {
        try {
            Customer customer = loginController.authenticate(
                    customerIdField.getText(), pinField.getText());

            AccountView accountView = new AccountView(stage, customer);
            accountView.show();

        } catch (BankingException e) {
            messageLabel.setText(e.getMessage());
        }
    }

    // Hands the four details to the controller. On success it goes back to
    // the sign-in screen with the new customer number already filled in
    private void handleRegister() {
        try {
            Customer created = loginController.register(
                    firstNameField.getText(), surnameField.getText(),
                    addressField.getText(), newPinField.getText());

            show();
            customerIdField.setText(created.getCustomerId());
            messageLabel.setStyle("-fx-text-fill: " + ON_BLUE_OK + ";"
                    + "-fx-font-weight: bold;");
            messageLabel.setText("Customer " + created.getCustomerId()
                    + " created. Enter your PIN to sign in.");

        } catch (BankingException e) {
            registerMessageLabel.setText(e.getMessage());
        }
    }

    // Shows a message box
    public static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
