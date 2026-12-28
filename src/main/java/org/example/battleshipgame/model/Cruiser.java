
package org.example.battleshipgame.model;

/**
 * Represents a Cruiser occupying three cells.
 */
public class Cruiser extends Ship {

    public Cruiser() {
        super(3);
    }

    @Override
    public String getShipType() {
        return "Cruiser";
    }
}
