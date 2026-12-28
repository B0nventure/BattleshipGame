
package org.example.battleshipgame.model;

/**
 * Represents a Battleship occupying four cells.
 */
public class Battleship extends Ship {

    public Battleship() {
        super(4);
    }

    @Override
    public String getShipType() {
        return "Battleship";
    }
}
