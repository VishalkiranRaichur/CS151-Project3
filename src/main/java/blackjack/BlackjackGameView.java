package blackjack;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import manager.ScreenHelper;
import storage.HighScoreStorage;
import utils.EncryptionUtil;
import utils.MusicPlayer;

public class BlackjackGameView {

    private Stage stage;
    private BlackjackGame game;

    private VBox root;
    private VBox tableArea;

    private TextField betField;
    private Label messageLabel;
    private boolean scoreSaved;

    public BlackjackGameView(Stage stage) {
        this.stage = stage;
        this.game = new BlackjackGame();
        this.scoreSaved = false;

        createView();
        updateDisplay();

        // Project 3 music extra credit: play Blackjack music (safe if missing).
        MusicPlayer.playLoop("music/blackjack.mp3");
    }

    private void createView() {
        Label title = new Label("Blackjack");
        title.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: white;");

        betField = new TextField();
        betField.setPromptText("Enter bet amount");
        betField.setMaxWidth(180);

        Button newRoundButton = new Button("Start New Round");
        Button hitButton = new Button("Hit");
        Button standButton = new Button("Stand");
        Button saveButton = new Button("Save Game");
        Button loadButton = new Button("Load Game");

        newRoundButton.setOnAction(e -> startRound());

        hitButton.setOnAction(e -> {
            game.humanHit();
            updateDisplay();
        });

        standButton.setOnAction(e -> {
            game.humanStand();
            updateDisplay();
        });

        saveButton.setOnAction(e -> showSaveDialog());
        loadButton.setOnAction(e -> showLoadDialog());

        HBox buttons = new HBox(10, newRoundButton, hitButton, standButton, saveButton, loadButton);
        buttons.setAlignment(Pos.CENTER);

        VBox controls = new VBox(10, betField, buttons);
        controls.setAlignment(Pos.CENTER);

        tableArea = new VBox(10);
        tableArea.setAlignment(Pos.CENTER);

        messageLabel = new Label("Enter a bet and start a round.");
        messageLabel.setStyle("-fx-text-fill: white; -fx-font-size: 14px;");

        root = new VBox(12, title, tableArea, controls, messageLabel);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: #1f6f43;");
    }

    private void showSaveDialog() {
        String savePlain = game.saveState();
        // Extra credit: show encrypted save string (easy to copy/paste).
        String saveEncrypted = "ENC:" + EncryptionUtil.encrypt(savePlain);

        TextArea area = new TextArea(saveEncrypted);
        area.setEditable(false);
        area.setWrapText(true);
        area.setPrefRowCount(6);

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Save Blackjack Game");
        alert.setHeaderText("Copy this save string:");
        alert.getDialogPane().setContent(area);
        alert.showAndWait();
    }

    private void showLoadDialog() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setTitle("Load Blackjack Game");
        dialog.setHeaderText("Paste your save string below:");
        dialog.setContentText("Save string:");

        dialog.showAndWait().ifPresent(text -> {
            try {
                String trimmed = text == null ? "" : text.trim();
                String plainToLoad;

                if (trimmed.startsWith("ENC:")) {
                    plainToLoad = EncryptionUtil.decrypt(trimmed.substring("ENC:".length()));
                } else if (trimmed.startsWith("BJ_SAVE_V1")) {
                    // Backward compatibility: allow old unencrypted saves
                    plainToLoad = trimmed;
                } else {
                    // If user pasted only the Base64 part, try decrypting anyway.
                    plainToLoad = EncryptionUtil.decrypt(trimmed);
                }

                game.loadState(plainToLoad);
                scoreSaved = false;
                messageLabel.setText("Game loaded.");
                updateDisplay();
            } catch (Exception ex) {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Load Failed");
                alert.setHeaderText("Could not load that save string.");
                alert.setContentText(ex.getMessage());
                alert.showAndWait();
            }
        });
    }

    private void startRound() {
        try {
            int bet = Integer.parseInt(betField.getText());

            if (bet <= 0) {
                messageLabel.setText("Bet must be greater than 0.");
                return;
            }

            game.startRound(bet);
            scoreSaved = false;
            messageLabel.setText("Round started. Choose Hit or Stand.");
            updateDisplay();

        } catch (NumberFormatException e) {
            messageLabel.setText("Please enter a valid number for the bet.");
        }
    }

    private void updateDisplay() {
        tableArea.getChildren().clear();

        VBox dealerBox = createPlayerBox("Dealer", game.getDealer());
        tableArea.getChildren().add(dealerBox);

        HBox computerRow = new HBox(40);
        computerRow.setAlignment(Pos.CENTER);

        BlackjackPlayer computer1 = game.getPlayers().get(1);
        BlackjackPlayer computer2 = game.getPlayers().get(2);

        computerRow.getChildren().add(createPlayerBox(computer1.getName(), computer1));
        computerRow.getChildren().add(createPlayerBox(computer2.getName(), computer2));

        tableArea.getChildren().add(computerRow);

        BlackjackPlayer human = game.getPlayers().get(0);
        VBox humanBox = createPlayerBox("You", human);
        tableArea.getChildren().add(humanBox);

        if (game.isRoundOver()) {
            messageLabel.setText("Round is over. Start a new round.");

            if (!scoreSaved) {
                HighScoreStorage storage = new HighScoreStorage();
                storage.addScore("Blackjack", "Player", human.getMoney());
                scoreSaved = true;
            }
        }
    }

    private VBox createPlayerBox(String title, BlackjackPlayer player) {
        Label nameLabel = new Label(title);
        nameLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: white;");

        HBox cardsBox = new HBox(8);
        cardsBox.setAlignment(Pos.CENTER);

        if (player.getHand().getCards().isEmpty()) {
            Label emptyCard = createCardLabel("No cards");
            cardsBox.getChildren().add(emptyCard);
        } else {
            for (Card card : player.getHand().getCards()) {
                Label cardLabel = createCardLabel(card.toString());
                cardsBox.getChildren().add(cardLabel);
            }
        }

        Label moneyLabel = new Label("Money: " + player.getMoney() + " | Bet: " + player.getBet());
        moneyLabel.setStyle("-fx-text-fill: white;");

        Label totalLabel = new Label("Total: " + player.getHand().getValue());
        totalLabel.setStyle("-fx-text-fill: white;");

        VBox box = new VBox(8, nameLabel, cardsBox, moneyLabel, totalLabel);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(12));
        box.setStyle(
                "-fx-background-color: rgba(0,0,0,0.25);" +
                        "-fx-border-color: white;" +
                        "-fx-border-radius: 8;" +
                        "-fx-background-radius: 8;"
        );

        return box;
    }

    private Label createCardLabel(String text) {
        Label label = new Label(text);
        label.setMinSize(90, 55);
        label.setAlignment(Pos.CENTER);
        label.setWrapText(true);
        label.setStyle(
                "-fx-background-color: white;" +
                        "-fx-text-fill: black;" +
                        "-fx-border-color: black;" +
                        "-fx-border-radius: 6;" +
                        "-fx-background-radius: 6;" +
                        "-fx-font-size: 12px;" +
                        "-fx-padding: 6;"
        );
        return label;
    }

    public Parent getView() {
        ScrollPane scrollPane = new ScrollPane(root);
        scrollPane.setFitToWidth(true);
        scrollPane.setPannable(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        // Keep background consistent while scrolling
        scrollPane.setStyle("-fx-background: #1f6f43; -fx-background-color: #1f6f43;");

        return ScreenHelper.wrapWithToolbar(stage, scrollPane);
    }
}