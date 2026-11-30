package view;

import dao.DatabaseConnection;

import javafx.application.Application;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * The entry point of the Banking System.
 *
 * It prepares the database on first run and then shows the login screen.
 * Everything after that is handled by the view classes, which talk only
 * to the controllers.
 *
 * Run it from IntelliJ with the green Run button.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {

        try {
            DatabaseConnection.createSchemaIfMissing();
        } catch (Exception e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Database");
            alert.setHeaderText("The database could not be prepared");
            alert.setContentText(e.getMessage());
            alert.showAndWait();
            return;
        }

        primaryStage.setTitle("The Banking System");

        LoginView loginView = new LoginView(primaryStage);
        loginView.show();

        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}