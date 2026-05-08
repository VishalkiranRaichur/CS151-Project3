package manager;

import storage.UserStorage;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginView {

    private VBox root;

    public LoginView(Stage stage) {

        UserStorage userStorage = new UserStorage();

        Label title = new Label("Game Manager");
        title.setStyle("-fx-font-size: 28px; -fx-font-weight: bold;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        Button loginBtn = new Button("Log In");
        Button createBtn = new Button("Create Account");

        Label message = new Label();

        loginBtn.setOnAction(e -> {
            String username = usernameField.getText();
            String password = passwordField.getText();

            if (userStorage.login(username, password)) {
                MainMenuView mainMenu = new MainMenuView(stage);
                stage.getScene().setRoot(mainMenu.getView());
            } else {
                message.setText("Invalid username or password.");
            }
        });

        createBtn.setOnAction(e -> {
            String username = usernameField.getText();
            String password = passwordField.getText();

            if (userStorage.createAccount(username, password)) {
                message.setText("Account created successfully!");
            } else {
                message.setText("Could not create account. Try another username.");
            }
        });

        root = new VBox(15,
                title,
                usernameField,
                passwordField,
                loginBtn,
                createBtn,
                message
        );

        root.setAlignment(Pos.CENTER);
    }

    public Parent getView() {
        return root;
    }
}
