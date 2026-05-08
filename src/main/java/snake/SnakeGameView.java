package snake;

import javafx.animation.AnimationTimer;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.application.Platform;
import manager.ScreenHelper;
import storage.HighScoreStorage;
import utils.MusicPlayer;

import java.util.ArrayList;
import java.util.Random;

public class SnakeGameView {
    private static final int CELL_SIZE = 15;
    private static final int COLS = 40;
    private static final int ROWS = 27;
    private static final int BOARD_WIDTH = COLS * CELL_SIZE;
    private static final int BOARD_HEIGHT = ROWS * CELL_SIZE;
    private static final long MOVE_NANOS = 160_000_000; // slightly slower + smoother

    private Stage stage;
    private VBox root;
    private Pane board;

    private ArrayList<SnakeSegment> snake;
    private FoodEntity food;
    private ArrayList<Rectangle> backgroundTiles;

    private int directionX = CELL_SIZE;
    private int directionY = 0;
    private int pendingDirectionX = CELL_SIZE;
    private int pendingDirectionY = 0;
    private int score = 0;

    private Label scoreLabel;
    private Label messageLabel;
    private boolean scoreSaved = false;

    private AnimationTimer timer;
    private long lastMoveTime = 0;

    private boolean gameOver = false;
    private boolean paused = false;

    private Random random = new Random();

    public SnakeGameView(Stage stage) {
        this.stage = stage;
        createView();
        startGame();

        // Project 3 music extra credit: play Snake music (safe if missing).
        MusicPlayer.playLoop("music/snake.mp3");
    }

    private void createView() {
        Label title = new Label("Snake Game");
        title.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");

        scoreLabel = new Label("Score: 0");
        messageLabel = new Label("Click the game area once, then use arrow keys. ESC pauses.");

        board = new Pane();
        board.setPrefSize(BOARD_WIDTH, BOARD_HEIGHT);
        board.setMinSize(BOARD_WIDTH, BOARD_HEIGHT);
        board.setMaxSize(BOARD_WIDTH, BOARD_HEIGHT);
        board.setStyle("-fx-border-color: black; -fx-background-color: white;");
        board.setFocusTraversable(true);

        // Backup on-screen controls (D-pad)
        Button upButton = new Button("↑");
        Button downButton = new Button("↓");
        Button leftButton = new Button("←");
        Button rightButton = new Button("→");

        upButton.setFocusTraversable(false);
        downButton.setFocusTraversable(false);
        leftButton.setFocusTraversable(false);
        rightButton.setFocusTraversable(false);

        setArrowButtonStyle(upButton);
        setArrowButtonStyle(downButton);
        setArrowButtonStyle(leftButton);
        setArrowButtonStyle(rightButton);

        upButton.setOnAction(e -> {
            handleKey(KeyCode.UP);
            Platform.runLater(() -> root.requestFocus());
        });
        downButton.setOnAction(e -> {
            handleKey(KeyCode.DOWN);
            Platform.runLater(() -> root.requestFocus());
        });
        leftButton.setOnAction(e -> {
            handleKey(KeyCode.LEFT);
            Platform.runLater(() -> root.requestFocus());
        });
        rightButton.setOnAction(e -> {
            handleKey(KeyCode.RIGHT);
            Platform.runLater(() -> root.requestFocus());
        });

        HBox dirRow1 = new HBox(10, upButton);
        dirRow1.setAlignment(Pos.CENTER);
        HBox dirRow2 = new HBox(10, leftButton, downButton, rightButton);
        dirRow2.setAlignment(Pos.CENTER);
        VBox directionControls = new VBox(6, dirRow1, dirRow2);
        directionControls.setAlignment(Pos.CENTER);

        Button restartButton = new Button("Restart");
        restartButton.setFocusTraversable(false);
        restartButton.setOnAction(e -> startGame());

        HBox gameRow = new HBox(18, board, directionControls);
        gameRow.setAlignment(Pos.CENTER);

        // Layout:
        // Title, Score, Board+Arrows (right side), Message, Restart
        root = new VBox(12, title, scoreLabel, gameRow, messageLabel, restartButton);
        root.setAlignment(Pos.CENTER);
        root.setFocusTraversable(true);

        // Keep keyboard focus reliable: click anywhere on board to focus it.
        board.setOnMouseClicked(e -> board.requestFocus());
    }

    private void startGame() {
        board.getChildren().clear();

        drawBackground();

        snake = new ArrayList<>();
        score = 0;
        gameOver = false;
        paused = false;
        scoreSaved = false;
        directionX = CELL_SIZE;
        directionY = 0;
        pendingDirectionX = directionX;
        pendingDirectionY = directionY;
        lastMoveTime = System.nanoTime();

        scoreLabel.setText("Score: 0");
        messageLabel.setText("Click the game area once, then use arrow keys. ESC pauses.");

        SnakeSegment head = new SnakeSegment(CELL_SIZE, Color.GREEN);
        head.getShape().setX((COLS / 2) * CELL_SIZE);
        head.getShape().setY((ROWS / 2) * CELL_SIZE);

        snake.add(head);
        board.getChildren().add(head.getShape());

        createFood();

        if (timer != null) {
            timer.stop();
        }

        timer = new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (now - lastMoveTime >= MOVE_NANOS) {
                    moveSnake();
                    lastMoveTime = now;
                }
            }
        };

        timer.start();
        // Focus root after showing (scene-level handler will catch keys anyway).
        Platform.runLater(() -> root.requestFocus());
    }

    private void handleKey(KeyCode code) {
        if (code == KeyCode.ESCAPE) {
            paused = !paused;
            messageLabel.setText(paused ? "Paused" : "Game resumed");
            return;
        }

        // Queue the next direction so fast key presses don't get "lost" between frames.
        // Also prevent instant reverse direction (which can cause immediate self-collision).
        if (code == KeyCode.UP && directionY == 0) {
            pendingDirectionX = 0;
            pendingDirectionY = -CELL_SIZE;
        } else if (code == KeyCode.DOWN && directionY == 0) {
            pendingDirectionX = 0;
            pendingDirectionY = CELL_SIZE;
        } else if (code == KeyCode.LEFT && directionX == 0) {
            pendingDirectionX = -CELL_SIZE;
            pendingDirectionY = 0;
        } else if (code == KeyCode.RIGHT && directionX == 0) {
            pendingDirectionX = CELL_SIZE;
            pendingDirectionY = 0;
        }
    }


    private void moveSnake() {
        if (gameOver || paused) {
            return;
        }

        // Apply the queued direction at the start of the tick (stable + predictable).
        directionX = pendingDirectionX;
        directionY = pendingDirectionY;

        Rectangle head = snake.get(0).getShape();

        double newX = head.getX() + directionX;
        double newY = head.getY() + directionY;

        if (newX < 0 || newX >= BOARD_WIDTH || newY < 0 || newY >= BOARD_HEIGHT) {
            endGame();
            return;
        }

        for (SnakeSegment part : snake) {
            Rectangle partShape = part.getShape();
            if ((int) partShape.getX() == (int) newX && (int) partShape.getY() == (int) newY) {
                endGame();
                return;
            }
        }

        SnakeSegment newHead = new SnakeSegment(CELL_SIZE, Color.GREEN);
        newHead.getShape().setX(newX);
        newHead.getShape().setY(newY);

        snake.add(0, newHead);
        board.getChildren().add(newHead.getShape());

        if ((int) newHead.getShape().getX() == (int) food.getShape().getX()
                && (int) newHead.getShape().getY() == (int) food.getShape().getY()) {

            score += 10;
            scoreLabel.setText("Score: " + score);

            board.getChildren().remove(food.getShape());
            createFood();

        } else {
            SnakeSegment tail = snake.remove(snake.size() - 1);
            board.getChildren().remove(tail.getShape());
        }
    }

    private void createFood() {
        int col = random.nextInt(COLS);
        int row = random.nextInt(ROWS);

        double x = col * CELL_SIZE;
        double y = row * CELL_SIZE;

        while (isOnSnake(x, y)) {
            col = random.nextInt(COLS);
            row = random.nextInt(ROWS);
            x = col * CELL_SIZE;
            y = row * CELL_SIZE;
        }

        food = new FoodEntity(CELL_SIZE, Color.RED);
        food.getShape().setX(x);
        food.getShape().setY(y);

        board.getChildren().add(food.getShape());
    }

    private boolean isOnSnake(double x, double y) {
        for (SnakeSegment part : snake) {
            Rectangle partShape = part.getShape();
            if ((int) partShape.getX() == (int) x && (int) partShape.getY() == (int) y) {
                return true;
            }
        }

        return false;
    }

    private void endGame() {
        gameOver = true;

        if (timer != null) {
            timer.stop();
        }

        if (!scoreSaved) {
            HighScoreStorage storage = new HighScoreStorage();
            storage.addScore("Snake", "Player", score);
            scoreSaved = true;
        }

        messageLabel.setText("Game Over! Final Score: " + score + ". Click Restart to play again.");
    }

    private void setArrowButtonStyle(Button button) {
        button.setMinSize(44, 44);
        button.setPrefSize(44, 44);
        button.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");
    }

    private void drawBackground() {
        backgroundTiles = new ArrayList<>();

        Color a = Color.web("#ffffff");
        Color b = Color.web("#f2f2f2");

        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                Rectangle tile = new Rectangle(CELL_SIZE, CELL_SIZE);
                tile.setX(c * CELL_SIZE);
                tile.setY(r * CELL_SIZE);
                tile.setFill(((r + c) % 2 == 0) ? a : b);
                tile.setMouseTransparent(true);
                backgroundTiles.add(tile);
                board.getChildren().add(tile);
            }
        }
    }

public Parent getView() {
    ScrollPane scrollPane = new ScrollPane(root);
    scrollPane.setFitToWidth(true);
    scrollPane.setPannable(true);
    scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

    Parent view = ScreenHelper.wrapWithToolbar(stage, scrollPane);

    // Attach key handling at the Scene level (toolbar wrapper can steal focus).
    if (stage.getScene() != null) {
        stage.getScene().setOnKeyPressed(e -> handleKey(e.getCode()));
    }

    // 🖱️ regain focus when clicked
    view.setOnMouseClicked(e -> root.requestFocus());
    board.setOnMouseClicked(e -> root.requestFocus());

    // start focused (after added to scene)
    Platform.runLater(() -> root.requestFocus());

    return view;
}
}