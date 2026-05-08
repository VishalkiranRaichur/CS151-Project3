package app;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import manager.LoginView;

public class Main extends Application {

    @Override
    public void start(Stage stage) {

        LoginView loginView = new LoginView(stage);

        Scene scene = new Scene(loginView.getView(), 900, 600);

        stage.setTitle("CS 151 Project 3");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}