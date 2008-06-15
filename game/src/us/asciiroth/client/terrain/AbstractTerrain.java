package us.asciiroth.client.terrain;

import static us.asciiroth.client.core.Flags.TRAVERSABLE;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.AbstractPiece;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.effects.InFlightItem;

/**
 * A simple abstract adapter for the terrain interface. 
 */
public abstract class AbstractTerrain extends AbstractPiece implements Terrain {

    /**
     * Constructor.
     * @param name
     * @param flags
     * @param symbol
     */
    protected AbstractTerrain(String name, long flags, Symbol symbol) {
        super(name, flags, symbol);
    }
    /**
     * Constructor.
     * @param name
     * @param flags
     * @param color
     * @param symbol
     */
    protected AbstractTerrain(String name, long flags, Color color, Symbol symbol) {
        super(name, flags, color, symbol);
    }
    public boolean canEnter(Agent agent, Cell from, Cell to, Direction direction) {
        return (to.getTerrain().is(TRAVERSABLE));
    }
    public boolean canExit(Agent agent, Cell from, Cell to, Direction direction) {
        return (from.getTerrain().is(TRAVERSABLE));
    }
    public void onDrop(Event event, Cell itemLoc, Item item) {
    }
    public void onEnter(Event event, Agent agent, Cell from, Cell to, Direction dir) {
    }
    public void onExit(Event event, Agent agent, Cell from, Cell to, Direction dir) {
    }
    public void onFlyOver(Event event, Cell cell, InFlightItem flier) {
    }
    public void onAdjacentTo(Context context, Cell cell) {
    }
    public void onNotAdjacentTo(Context context, Cell cell) {
    }
}
