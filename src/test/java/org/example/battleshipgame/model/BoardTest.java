package org.example.battleshipgame.model;

import org.example.battleshipgame.util.ShotResult;
import org.junit.jupiter.api.Test;
import org.example.battleshipgame.controller.GameController;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the board and game functions using JUnit.
 */
class BoardTest {

    /**
     * Checks that the board starts with six ships.
     */
    @Test
    void boardShouldHaveSixShips() {
        Board board = new Board();

        assertEquals(6, board.getShips().size());
    }

    /**
     * Checks that the board has the correct number of each ship type.
     */
    @Test
    void boardShouldContainOneBattleshipTwoCruisersAndThreeDestroyers() {
        Board board = new Board();

        long battleships = board.getShips().stream()
                .filter(ship -> ship instanceof Battleship)
                .count();

        long cruisers = board.getShips().stream()
                .filter(ship -> ship instanceof Cruiser)
                .count();

        long destroyers = board.getShips().stream()
                .filter(ship -> ship instanceof Destroyer)
                .count();

        assertEquals(1, battleships);
        assertEquals(2, cruisers);
        assertEquals(3, destroyers);
    }

    /**
     * Checks that coordinates outside the board are rejected.
     */
    @Test
    void boardShouldRejectInvalidCoordinates() {
        Board board = new Board();

        assertFalse(board.isWithinBounds(-1, 0));
        assertFalse(board.isWithinBounds(0, 10));
        assertFalse(board.isWithinBounds(10, 10));
    }

    /**
     * Checks that a cell cannot be attacked more than once.
     */
    @Test
    void boardShouldRejectRepeatedAttacks() {
        Board board = new Board();

        int row = 0;
        int col = 0;

        ShotResult firstAttack = board.fireAt(row, col);
        ShotResult secondAttack = board.fireAt(row, col);

        assertNotEquals(ShotResult.INVALID, firstAttack);
        assertEquals(ShotResult.ALREADY_ATTACKED, secondAttack);
    }

    /**
     * Checks that all six ships are available at the start of a game.
     */
    @Test
    void boardShouldStartWithAllShipsRemaining() {
        Board board = new Board();

        assertEquals(6, board.getRemainingShips());
        assertFalse(board.areAllShipsSunk());
    }

    /**
     * Checks that every cell on the board is created correctly.
     */
    @Test
    void everyBoardCellShouldBeWithinValidBounds() {
        Board board = new Board();

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                assertNotNull(board.getCell(row, col));
            }
        }
    }

    /**
     * Checks that all ships are placed on the board.
     */
    @Test
    void boardShouldPlaceAllShipsOnBoard() {
        Board board = new Board();

        int occupiedCells = 0;

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {
                if (board.getCell(row, col).containsShip()) {
                    occupiedCells++;
                }
            }
        }

        assertEquals(16, occupiedCells,
                "All six ships should occupy exactly 16 cells.");
    }

    /**
     * Checks that ships are not placed next to each other.
     */
    @Test
    void shipsShouldNotTouchEachOther() {
        Board board = new Board();

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {

                Ship currentShip = board.getShipAt(row, col);

                if (currentShip == null) {
                    continue;
                }

                for (int r = row - 1; r <= row + 1; r++) {
                    for (int c = col - 1; c <= col + 1; c++) {

                        if (!board.isWithinBounds(r, c)) {
                            continue;
                        }

                        Ship neighbouringShip = board.getShipAt(r, c);

                        assertTrue(
                                neighbouringShip == null ||
                                        neighbouringShip == currentShip,
                                "Different ships must not touch each other."
                        );
                    }
                }
            }
        }
    }

    /**
     * Checks that attacking a cell containing a ship registers a hit.
     */
    @Test
    void attackingShipShouldReturnHit() {
        Board board = new Board();

        boolean shotAtShip = false;

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {

                if (board.getCell(row, col).containsShip()) {
                    ShotResult result = board.fireAt(row, col);

                    assertTrue(
                            result == ShotResult.HIT ||
                                    result == ShotResult.SUNK,
                            "Attacking a ship should register a hit or sink it."
                    );

                    shotAtShip = true;
                    break;
                }
            }

            if (shotAtShip) {
                break;
            }
        }

        assertTrue(shotAtShip, "A ship should be present on the board.");
    }

    /**
     * Checks that attacking an empty cell registers a miss.
     */
    @Test
    void attackingEmptyCellShouldReturnMiss() {
        Board board = new Board();

        boolean shotAtEmptyCell = false;

        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {

                if (!board.getCell(row, col).containsShip()) {
                    ShotResult result = board.fireAt(row, col);

                    assertEquals(
                            ShotResult.MISS,
                            result,
                            "Attacking an empty cell should register a miss."
                    );

                    shotAtEmptyCell = true;
                    break;
                }
            }

            if (shotAtEmptyCell) {
                break;
            }
        }

        assertTrue(shotAtEmptyCell, "An empty cell should be available.");
    }

    /**
     * Checks that a ship is marked as sunk after all its cells are hit.
     */
    @Test
    void shipShouldBeSunkAfterAllItsCellsAreHit() {
        Board board = new Board();

        Ship targetShip = null;
        int targetRow = -1;
        int targetCol = -1;

        // Find a ship on the board.
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {

                Ship ship = board.getShipAt(row, col);

                if (ship != null) {
                    targetShip = ship;
                    targetRow = row;
                    targetCol = col;
                    break;
                }
            }

            if (targetShip != null) {
                break;
            }
        }

        assertNotNull(targetShip);

        // Find and attack every cell belonging to that ship.
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {

                if (board.getShipAt(row, col) == targetShip) {
                    ShotResult result = board.fireAt(row, col);

                    if (targetShip.getHitsTaken() == targetShip.getSize()) {
                        assertEquals(ShotResult.SUNK, result);
                    } else {
                        assertEquals(ShotResult.HIT, result);
                    }
                }
            }
        }

        assertTrue(targetShip.isSunk());
        assertEquals(5, board.getRemainingShips());
    }

    /**
     * Checks that the game ends when all ships have been sunk.
     */
    @Test
    void gameShouldEndWhenAllShipsAreSunk() {
        GameController controller = new GameController();
        Board board = controller.getBoard();

        // Attack every cell containing a ship.
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {

                if (board.getCell(row, col).containsShip()) {
                    controller.fireShot(row, col);
                }
            }
        }

        assertTrue(controller.isGameOver(),
                "The game should end when all ships are sunk.");

        assertEquals(0, controller.getRemainingShips(),
                "No ships should remain.");

        assertEquals(ShotResult.GAME_OVER, controller.fireShot(0, 0),
                "Further attacks should be rejected after game over.");
    }

    /**
     * Checks that starting a new game resets the board and game status.
     */
    @Test
    void startingNewGameShouldResetGameState() {
        GameController controller = new GameController();

        Board originalBoard = controller.getBoard();

        // Destroy every ship to finish the game.
        for (int row = 0; row < Board.SIZE; row++) {
            for (int col = 0; col < Board.SIZE; col++) {

                if (originalBoard.getCell(row, col).containsShip()) {
                    controller.fireShot(row, col);
                }
            }
        }

        assertTrue(controller.isGameOver());
        assertEquals(0, controller.getRemainingShips());

        // Start a new game.
        controller.startNewGame();

        assertFalse(controller.isGameOver(),
                "A new game should not be marked as over.");

        assertEquals(6, controller.getRemainingShips(),
                "A new game should restore all six ships.");

        assertNotSame(originalBoard, controller.getBoard(),
                "A new game should create a fresh board.");
    }

    /**
     * Checks that a sunk ship cannot receive any more hits.
     */
    @Test
    void sunkShipShouldNotReceiveAdditionalHits() {
        Ship ship = new Destroyer();

        ship.recordHit();
        ship.recordHit();

        assertTrue(ship.isSunk());
        assertEquals(2, ship.getHitsTaken());

        // Attempt another hit after the ship has sunk.
        ship.recordHit();

        assertEquals(2, ship.getHitsTaken(),
                "A sunk ship should not receive additional hits.");
    }
}