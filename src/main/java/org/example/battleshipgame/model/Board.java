
package org.example.battleshipgame.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import org.example.battleshipgame.util.Orientation;
import org.example.battleshipgame.util.ShotResult;

/**
 * Manages the Battleship game board and its ships.
 * The board consists of a 10 by 10 grid.
 */
public class Board {

    public static final int SIZE = 10;

    private final Cell[][] cells;
    private final Ship[][] shipGrid;
    private final List<Ship> ships;
    private final Random random = new Random();

    /**
     * Creates a new board and initialises its cells and fleet.
     */
    public Board() {
        cells = new Cell[SIZE][SIZE];
        shipGrid = new Ship[SIZE][SIZE];
        ships = new ArrayList<>();

        initialiseCells();
        createFleet();
        placeShipsRandomly();
    }

    /**
     * Initialises all 100 cells as empty cells.
     */
    private void initialiseCells() {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                cells[row][col] = new Cell();
            }
        }
    }

    /**
     * Creates the six ships required for the game.
     */
    private void createFleet() {
        ships.add(new Battleship());
        ships.add(new Cruiser());
        ships.add(new Cruiser());
        ships.add(new Destroyer());
        ships.add(new Destroyer());
        ships.add(new Destroyer());
    }


    /**
     * Randomly places all ships on the board.
     * Ships are placed without overlapping or touching.
     */
    public void placeShipsRandomly() {

        int maximumRestarts = 100;

        for (int restart = 0; restart < maximumRestarts; restart++) {

            clearShipPlacements();

            boolean allShipsPlaced = true;

            for (Ship ship : ships) {

                boolean placed = false;

                for (int attempt = 0; attempt < 1000; attempt++) {

                    int row = random.nextInt(SIZE);
                    int col = random.nextInt(SIZE);

                    Orientation orientation = random.nextBoolean()
                            ? Orientation.HORIZONTAL
                            : Orientation.VERTICAL;

                    if (canPlaceShip(ship, row, col, orientation)) {
                        placeShip(ship, row, col, orientation);
                        placed = true;
                        break;
                    }
                }

                if (!placed) {
                    allShipsPlaced = false;
                    break;
                }
            }

            if (allShipsPlaced) {
                return;
            }
        }

        throw new IllegalStateException(
                "Unable to place all ships on the board."
        );
    }

    /**
     * Checks whether a ship can be placed at a given position.
     * Ships cannot overlap or touch other ships.
     *
     * @param ship the ship being placed
     * @param startRow the starting row
     * @param startCol the starting column
     * @param orientation the placement direction
     * @return true if the placement is valid
     */
    public boolean canPlaceShip(
            Ship ship,
            int startRow,
            int startCol,
            Orientation orientation) {

        for (int i = 0; i < ship.getSize(); i++) {

            int row = startRow;
            int col = startCol;

            if (orientation == Orientation.HORIZONTAL) {
                col += i;
            } else {
                row += i;
            }

            // Check whether the ship extends outside the board.
            if (!isWithinBounds(row, col)) {
                return false;
            }

            // Check the surrounding eight cells.
            for (int r = row - 1; r <= row + 1; r++) {
                for (int c = col - 1; c <= col + 1; c++) {

                    if (isWithinBounds(r, c)
                            && shipGrid[r][c] != null) {
                        return false;
                    }
                }
            }
        }

        return true;
    }

    /**
     * Places a ship on the board after validation.
     *
     * @param ship the ship to place
     * @param startRow the starting row
     * @param startCol the starting column
     * @param orientation the placement direction
     */
    private void placeShip(
            Ship ship,
            int startRow,
            int startCol,
            Orientation orientation) {

        for (int i = 0; i < ship.getSize(); i++) {

            int row = startRow;
            int col = startCol;

            if (orientation == Orientation.HORIZONTAL) {
                col += i;
            } else {
                row += i;
            }

            shipGrid[row][col] = ship;
            cells[row][col].setContainsShip(true);
        }
    }

    /**
     * Removes all existing ship placements.
     * Used when a placement attempt needs to restart.
     */
    private void clearShipPlacements() {

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {

                shipGrid[row][col] = null;
                cells[row][col].setContainsShip(false);
            }
        }
    }


    /**
     * Processes a shot at the specified board position.
     *
     * @param row the target row
     * @param col the target column
     * @return the result of the shot
     */
    public ShotResult fireAt(int row, int col) {

        // Check whether the coordinates are valid.
        if (!isWithinBounds(row, col)) {
            return ShotResult.INVALID;
        }

        Cell cell = cells[row][col];

        // Prevent the same position from being attacked twice.
        if (cell.isAttacked()) {
            return ShotResult.ALREADY_ATTACKED;
        }

        // Record that this cell has been attacked.
        cell.setAttacked(true);

        // Check whether the cell contains a ship.
        Ship ship = shipGrid[row][col];

        if (ship == null) {
            return ShotResult.MISS;
        }

        // Record damage to the ship.
        ship.recordHit();

        // Check whether the ship has been sunk.
        if (ship.isSunk()) {
            return ShotResult.SUNK;
        }

        return ShotResult.HIT;
    }

    /**
     * Checks whether all ships in the fleet have been sunk.
     *
     * @return true if every ship has sunk
     */
    public boolean areAllShipsSunk() {

        for (Ship ship : ships) {
            if (!ship.isSunk()) {
                return false;
            }
        }

        return true;
    }

    /**
     * Counts how many ships are still afloat.
     *
     * @return the number of ships not yet sunk
     */
    public int getRemainingShips() {

        int remaining = 0;

        for (Ship ship : ships) {
            if (!ship.isSunk()) {
                remaining++;
            }
        }

        return remaining;
    }



    /**
     * Returns the cell at the specified position.
     *
     * @param row the row index
     * @param col the column index
     * @return the requested cell
     */
    public Cell getCell(int row, int col) {
        if (!isWithinBounds(row, col)) {
            throw new IndexOutOfBoundsException("Invalid board position.");
        }

        return cells[row][col];
    }


    public Ship getShipAt(int row, int col) {
        if (!isWithinBounds(row, col)) {
            throw new IndexOutOfBoundsException("Invalid board position.");
        }

        return shipGrid[row][col];
    }


    /**
     * Returns an unmodifiable view of the fleet.
     *
     * @return the list of ships
     */
    public List<Ship> getShips() {
        return Collections.unmodifiableList(ships);
    }

    /**
     * Checks whether a position is within the board boundaries.
     *
     * @param row the row index
     * @param col the column index
     * @return true if the position is valid
     */
    public boolean isWithinBounds(int row, int col) {
        return row >= 0 && row < SIZE
                && col >= 0 && col < SIZE;
    }
}
