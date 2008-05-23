package us.asciiroth.client.items;

import java.util.Iterator;

import us.asciiroth.client.Registry;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;

/**
 * A grenade that can be thrown and that explodes just like a fireball. 
 * These are really quite deadly and should be available in sparse quantities.
 *
 */
public class Grenade extends AbstractItem implements Weapon {

    /** Fire that explodes into adjacent cells upon a hit. */
    protected final Fire fire;
    
    Grenade(String name, Symbol symbol) {
        super(name, symbol);
        this.fire = (Fire)Registry.get().getPiece(Fire.class);
    }
    /** Constructor. */
    public Grenade() {
        super("Grenade", new Symbol("&sigma", Color.OLIVE));
        this.fire = (Fire)Registry.get().getPiece(Fire.class);
    }
    @Override
    public void onUse(Event event) {
        event.addMessage(event.getBoard().getCurrentCell(), 
            "Just throw a grenade to use it, but stand back");
    }
    @Override
    public void onThrowEnd(Event event, Cell cell) {
        event.cancel();
        for (Cell adj : cell.getAdjacentCells(null)) {
            // Using the player here as the only convenient agent we have to call this method
            if (adj.getApparentTerrain().canEnter(event.getPlayer(), event.getDirection(), cell, adj)) {
                adj.getEffects().add(this.fire);
            }
        }
        cell.getEffects().add(this.fire);
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<Grenade>() {
        public Grenade create(String[] args) {
            return new Grenade();
        }
    };
}
