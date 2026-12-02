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

// The login screen. It collects the customer number and PIN, hands them to
// LoginController and displays whatever comes back. It does not check the
// PIN itself and it does not touch the database
public class LoginView {

    private static final String PRIMARY = "#123A6B";

    // Text colours 
    private static final String ON_BLUE = "#DCE6F5";
    private static final String ON_BLUE_ERROR = "#FFB3AB";

    // White on blue, so the button does not disappear into the background
    private static final String SIGN_IN_BUTTON =
            "-fx-background-color: white;"
                    + "-fx-text-fill: " + PRIMARY + ";"
                    + "-fx-font-weight: bold;"
                    + "-fx-font-size: 14px;"
                    + "-fx-padding: 9 34 9 34;"
                    + "-fx-background-radius: 6;";

    private Stage stage;
    private LoginController loginController;

    private TextField customerIdField;
    private PasswordField pinField;
    private Label messageLabel;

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
        layout.getChildren().add(messageLabel);

        loginButton.setOnAction(event -> handleLogin());

        stage.setScene(new Scene(layout, 520, 360));
    }

    // Passes the input to the controller, then either moves to the next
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

    // Shows a message box
    public static void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
