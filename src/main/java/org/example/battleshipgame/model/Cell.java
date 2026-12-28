package org.example.battleshipgame.model;

/**
 * Represents a single square on the Battleship board.
 * Stores whether the cell contains a ship and whether it has been attacked.
 */
public class Cell {

    private boolean containsShip;
    private boolean attacked;

    /**
     * Creates a cell that is empty and has not been attacked.
     */
    public Cell() {
        this.containsShip = false;
        this.attacked = false;
    }

    /**
     * Checks whether this cell contains a ship.
     *
     * @return true if the cell contains a ship
     */
    public boolean containsShip() {
        return containsShip;
    }

    /**
     * Sets whether this cell contains a ship.
     *
     * @param containsShip true if the cell contains a ship
     */
    public void setContainsShip(boolean containsShip) {
        this.containsShip = containsShip;
    }

    /**
     * Checks whether this cell has been attacked.
     *
     * @return true if the cell has been attacked
     */
    public boolean isAttacked() {
        return attacked;
    }

    /**
     * Sets whether this cell has been attacked.
     *
     * @param attacked true if the cell has been attacked
     */
    public void setAttacked(boolean attacked) {
        this.attacked = attacked;
    }
}