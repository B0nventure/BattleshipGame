
package org.example.battleshipgame.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import org.example.battleshipgame.controller.GameController;
import org.example.battleshipgame.util.ShotResult;

/**
 * Creates and manages the visual interface for the Battleship game.
 * Displays the game board and updates it after each player attack.
 */
public class GameView {

    private final GameController controller;

    private final Button[][] boardButtons;
    private final Label statusLabel;
    private final Label remainingShipsLabel;

    private final BorderPane root;

    public GameView() {
        controller = new GameController();
        boardButtons = new Button[10][10];

        statusLabel = new Label("Select a square to attack.");
        remainingShipsLabel = new Label("Ships remaining: 6");

        root = new BorderPane();

        createLayout();
        createBoard();
    }

    /**
     * Creates the main layout of the game window.
     */
    private void createLayout() {

        Label title = new Label("BATTLESHIP");
        title.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;" +
                        "-fx-text-fill: #16324F;"
        );

        Label instructions = new Label(
                "Find and sink all six enemy ships."
        );

        VBox heading = new VBox(8, title, instructions);
        heading.setAlignment(Pos.CENTER);
        heading.setPadding(new Insets(20));

        remainingShipsLabel.setStyle(
                "-fx-font-size: 15px;" +
                        "-fx-font-weight: bold;"
        );

        statusLabel.setStyle(
                "-fx-font-size: 14px;" +
                        "-fx-text-fill: #333333;"
        );

        Button newGameButton = new Button("New Game");
        newGameButton.setOnAction(event -> startNewGame());

        HBox controls = new HBox(
                20,
                remainingShipsLabel,
                newGameButton
        );

        controls.setAlignment(Pos.CENTER);
        controls.setPadding(new Insets(15));

        VBox bottomSection = new VBox(10, statusLabel, controls);
        bottomSection.setAlignment(Pos.CENTER);
        bottomSection.setPadding(new Insets(10));

        root.setTop(heading);
        root.setCenter(createBoardContainer());
        root.setBottom(bottomSection);

        root.setPadding(new Insets(10));
        root.setStyle("-fx-background-color: #F4F7FA;");
    }

    /**
     * Creates the 10 by 10 grid of clickable buttons.
     */
    private void createBoard() {

        GridPane grid = (GridPane) root.getCenter();

        for (int col = 0; col < 10; col++) {
            Label columnLabel = new Label(
                    String.valueOf((char) ('A' + col))
            );

            columnLabel.setMinSize(40, 25);
            columnLabel.setAlignment(Pos.CENTER);

            grid.add(columnLabel, col + 1, 0);
        }

        for (int row = 0; row < 10; row++) {

            Label rowLabel = new Label(
                    String.valueOf(row + 1)
            );

            rowLabel.setMinSize(25, 40);
            rowLabel.setAlignment(Pos.CENTER);

            grid.add(rowLabel, 0, row + 1);

            for (int col = 0; col < 10; col++) {

                Button cellButton = new Button();

                cellButton.setMinSize(40, 40);
                cellButton.setMaxSize(40, 40);

                cellButton.setStyle(
                        "-fx-background-color: #4A90E2;" +
                                "-fx-border-color: white;" +
                                "-fx-border-width: 1;"
                );

                final int selectedRow = row;
                final int selectedCol = col;

                cellButton.setOnAction(event ->
                        handleAttack(
                                selectedRow,
                                selectedCol,
                                cellButton
                        )
                );

                boardButtons[row][col] = cellButton;

                grid.add(cellButton, col + 1, row + 1);
            }
        }
    }

    /**
     * Creates the container holding the game grid.
     */
    private GridPane createBoardContainer() {

        GridPane grid = new GridPane();

        grid.setAlignment(Pos.CENTER);
        grid.setHgap(2);
        grid.setVgap(2);

        return grid;
    }

    /**
     * Processes a player's attack and updates the selected cell.
     */
    private void handleAttack(
            int row,
            int col,
            Button cellButton
    ) {

        ShotResult result = controller.fireShot(row, col);

        switch (result) {

            case HIT:
                cellButton.setStyle(
                        "-fx-background-color: #E74C3C;" +
                                "-fx-border-color: white;"
                );
                cellButton.setText("X");
                statusLabel.setText("Hit! You damaged a ship.");
                break;

            case MISS:
                cellButton.setStyle(
                        "-fx-background-color: #B0BEC5;" +
                                "-fx-border-color: white;"
                );
                cellButton.setText("O");
                statusLabel.setText("Miss! No ship at this location.");
                break;

            case SUNK:
                cellButton.setStyle(
                        "-fx-background-color: #8E44AD;" +
                                "-fx-border-color: white;"
                );
                cellButton.setText("X");
                statusLabel.setText("Excellent! You sank a ship.");
                break;

            case ALREADY_ATTACKED:
                statusLabel.setText("You have already attacked this square!");
                statusLabel.setStyle(
                        "-fx-font-size: 14px;" +
                                "-fx-font-weight: bold;" +
                                "-fx-text-fill: #E67E22;"
                );
                return;
            case GAME_OVER:
                statusLabel.setText("The game is already over. Start a new game.");
                return;

            default:
                statusLabel.setText("Invalid move.");
                return;
        }


        remainingShipsLabel.setText(
                "Ships remaining: " + controller.getRemainingShips()
        );

        if (controller.isGameOver()) {
            statusLabel.setText(
                    "Congratulations! You sank every ship. You win!"
            );
        }
    }

    /**
     * Starts a fresh game and resets the board display.
     */
    private void startNewGame() {

        controller.startNewGame();

        for (int row = 0; row < 10; row++) {
            for (int col = 0; col < 10; col++) {

                Button cellButton = boardButtons[row][col];

                cellButton.setText("");
                cellButton.setDisable(false);

                cellButton.setStyle(
                        "-fx-background-color: #4A90E2;" +
                                "-fx-border-color: white;" +
                                "-fx-border-width: 1;"
                );
            }
        }

        remainingShipsLabel.setText("Ships remaining: 6");
        statusLabel.setText("New game started. Select a square to attack.");
    }

    /**
     * Returns the main game layout.
     */
    public BorderPane getRoot() {
        return root;
    }
}
