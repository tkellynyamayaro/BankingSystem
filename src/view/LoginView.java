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
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

// The login screen collects the customer number and PIN, hands them to
// LoginController and displays whatever comes back
// It does not check the PIN itself and it does not touch the database

public class LoginView {

    private Stage stage;
    private LoginController loginController;

    private TextField customerIdField;
    private PasswordField pinField;
    private Label messageLabel;

    public LoginView(Stage stage) {
        this.stage = stage;
        this.loginController = new LoginController();
    }

    // Builds the screen and puts it on the stage.
    public void show() {

        Label heading = new Label("Kelly Banking System");
        heading.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label subHeading = new Label("Please sign in to your accounts");

        customerIdField = new TextField();
        customerIdField.setPromptText("C001");

        pinField = new PasswordField();
        pinField.setPromptText("your PIN");

        Button loginButton = new Button("Sign in");

        messageLabel = new Label("");
        messageLabel.setStyle("-fx-text-fill: #A6262E;");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setAlignment(Pos.CENTER);
        form.add(new Label("Customer number"), 0, 0);
        form.add(customerIdField, 1, 0);
        form.add(new Label("PIN"), 0, 1);
        form.add(pinField, 1, 1);

        VBox layout = new VBox(15);
        layout.setPadding(new Insets(30));
        layout.setAlignment(Pos.CENTER);
        layout.getChildren().add(heading);
        layout.getChildren().add(subHeading);
        layout.getChildren().add(form);
        layout.getChildren().add(loginButton);
        layout.getChildren().add(messageLabel);

        loginButton.setOnAction(event -> handleLogin());

        stage.setScene(new Scene(layout, 520, 340));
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

    // Shows a message box, thr other screens use this too
    public static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}