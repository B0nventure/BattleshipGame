
package org.example.battleshipgame.model;

/**
 * Abstract parent class representing a ship in the Battleship game.
 * Stores common ship information and manages damage.
 */
public abstract class Ship {

    private final int size;
    private int hitsTaken;

    /**
     * Creates a ship with a specified size.
     *
     * @param size the number of cells occupied by the ship
     */
    public Ship(int size) {
        this.size = size;
        this.hitsTaken = 0;
    }

    /**
     * Records a successful hit on this ship.
     */
    public void recordHit() {
        if (!isSunk()) {
            hitsTaken++;
        }
    }

    /**
     * Checks whether all sections of the ship have been hit.
     *
     * @return true if the ship has sunk, otherwise false
     */
    public boolean isSunk() {
        return hitsTaken >= size;
    }

    public int getSize() {
        return size;
    }

    public int getHitsTaken() {
        return hitsTaken;
    }

    /**
     * Returns the specific name of the ship.
     *
     * @return the ship type
     */
    public abstract String getShipType();
}
