package manager;

import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import utils.MusicPlayer;

public class ScreenHelper {

    public static Parent wrapWithToolbar(Stage stage, Parent centerContent) {
        Button mainMenuButton = new Button("Main Menu");

        mainMenuButton.setOnAction(e -> {
            // Stop any currently playing game music when returning home.
            MusicPlayer.stop();
            MainMenuView mainMenuView = new MainMenuView(stage);
            stage.getScene().setRoot(mainMenuView.getView());
        });

        ToolBar toolbar = new ToolBar(mainMenuButton);

        BorderPane layout = new BorderPane();
        layout.setTop(toolbar);
        layout.setCenter(centerContent);

        return layout;
    }
}