package manager;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import storage.HighScoreStorage;
import java.util.ArrayList;
import snake.SnakeGameView;
import blackjack.BlackjackGameView;

public class MainMenuView {

    private VBox root;
    private Stage stage;

    public MainMenuView(Stage stage) {
        this.stage = stage;

        HighScoreStorage highScoreStorage = new HighScoreStorage();

        Label title = new Label("Main Menu");
        title.setStyle("-fx-font-size: 34px; -fx-font-weight: bold;");

        Label blackjackScoresTitle = new Label("Top 5 Blackjack Scores");
        Label snakeScoresTitle = new Label("Top 5 Snake Scores");

        VBox blackjackScoresBox = new VBox(5);
        blackjackScoresBox.setAlignment(Pos.CENTER);

        VBox snakeScoresBox = new VBox(5);
        snakeScoresBox.setAlignment(Pos.CENTER);

        ArrayList<String> blackjackScores = highScoreStorage.getTopScores("Blackjack");
        ArrayList<String> snakeScores = highScoreStorage.getTopScores("Snake");

        for (String score : blackjackScores) {
            blackjackScoresBox.getChildren().add(new Label(score));
        }

        for (String score : snakeScores) {
            snakeScoresBox.getChildren().add(new Label(score));
        }

        Button blackjackBtn = new Button("Play Blackjack");
        Button snakeBtn = new Button("Play Snake");
        Button futureGame1 = new Button("Future Game 1");
        Button futureGame2 = new Button("Future Game 2");

        futureGame1.setDisable(true);
        futureGame2.setDisable(true);

        Label info = new Label("Choose a game to play.");

        VBox scoresArea = new VBox(10,
                blackjackScoresTitle,
                blackjackScoresBox,
                snakeScoresTitle,
                snakeScoresBox
        );
        scoresArea.setAlignment(Pos.CENTER);
        scoresArea.setPadding(new Insets(16));
        scoresArea.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #c9c9c9;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );

        VBox gameArea = new VBox(15,
                blackjackBtn,
                snakeBtn,
                futureGame1,
                futureGame2,
                info
        );

        gameArea.setAlignment(Pos.CENTER);
        gameArea.setPadding(new Insets(16));
        gameArea.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #c9c9c9;" +
                        "-fx-border-radius: 10;" +
                        "-fx-background-radius: 10;"
        );

        HBox content = new HBox(22, scoresArea, gameArea);
        content.setAlignment(Pos.CENTER);

        root = new VBox(22, title, content);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(28));
        root.setStyle("-fx-background-color: #f3f4f6;");

        blackjackBtn.setOnAction(e -> {
            BlackjackGameView blackjackView = new BlackjackGameView(stage);
            stage.getScene().setRoot(blackjackView.getView());
        });

        snakeBtn.setOnAction(e -> {
            SnakeGameView snakeView = new SnakeGameView(stage);
            stage.getScene().setRoot(snakeView.getView());
        });
    }

    public Parent getView() {
        return ScreenHelper.wrapWithToolbar(stage, root);
    }
}