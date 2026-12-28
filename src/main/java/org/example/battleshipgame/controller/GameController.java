
package org.example.battleshipgame.controller;

import org.example.battleshipgame.model.Board;
import org.example.battleshipgame.util.ShotResult;

/**
 * Controls the Battleship game.
 * Connects the board with the game interface.
 */
public class GameController {

    private Board board;
    private boolean gameOver;

    /**
     * Creates the controller and starts a new game.
     */
    public GameController() {
        startNewGame();
    }

    /**
     * Starts a new game with a new board.
     */
    public void startNewGame() {
        board = new Board();
        gameOver = false;
    }

    /**
     * Handles a player's attack.
     *
     * @param row the selected row
     * @param col the selected column
     * @return the result of the attack
     */
    public ShotResult fireShot(int row, int col) {

        if (gameOver) {
            return ShotResult.GAME_OVER;
        }

        ShotResult result = board.fireAt(row, col);

        if (board.areAllShipsSunk()) {
            gameOver = true;
        }

        return result;
    }

    /**
     * Gets the current game board.
     *
     * @return the current board
     */
    public Board getBoard() {
        return board;
    }

    /**
     * Checks if the game has ended.
     *
     * @return true if all ships have been sunk
     */
    public boolean isGameOver() {
        return gameOver;
    }

    /**
     * Gets the number of ships remaining.
     *
     * @return the number of remaining ships
     */
    public int getRemainingShips() {
        return board.getRemainingShips();
    }
}
