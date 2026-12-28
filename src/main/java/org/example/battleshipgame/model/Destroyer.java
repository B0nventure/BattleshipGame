
package org.example.battleshipgame.model;

/**
 * Represents a Destroyer occupying two cells.
 */
public class Destroyer extends Ship {

    public Destroyer() {
        super(2);
    }

    @Override
    public String getShipType() {
        return "Destroyer";
    }
}
