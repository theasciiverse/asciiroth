package us.asciiroth.client.terrain;

import static us.asciiroth.client.core.Flags.AQUATIC;
import static us.asciiroth.client.core.Flags.FIRE_RESISTANT;
import static us.asciiroth.client.core.Flags.FLIER;
import static us.asciiroth.client.core.Flags.LAVITIC;
import static us.asciiroth.client.core.Flags.PENETRABLE;
import static us.asciiroth.client.core.Flags.TRAVERSABLE;
import static us.asciiroth.client.core.Flags.ETHEREAL;
import static us.asciiroth.client.core.Flags.WATER_RESISTANT;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.AbstractPiece;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.effects.InFlightItem;
import us.asciiroth.client.items.Grenade;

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
    
    // TODO: Can agents just be fire resistant or water resistant? That's a little 
    // different than lavitic/aquatic... the latter can only move in those mediums,
    // while the former can use those mediums and more
    
    public boolean canEnter(Agent agent, Cell from, Cell to, Direction direction) {
        return (
            to.getTerrain().is(TRAVERSABLE) ||
            (to.getTerrain().is(PENETRABLE) && agent.is(FLIER)) ||     
            (to.getTerrain().is(LAVITIC) && agent.is(LAVITIC)) ||
            (to.getTerrain().is(AQUATIC) && agent.is(AQUATIC))
        );
    }
    public boolean canExit(Agent agent, Cell from, Cell to, Direction direction) {
        return (
             from.getTerrain().is(TRAVERSABLE) ||
            (from.getTerrain().is(PENETRABLE) && agent.is(FLIER)) ||     
            (from.getTerrain().is(LAVITIC) && agent.is(LAVITIC)) ||
            (from.getTerrain().is(AQUATIC) && agent.is(AQUATIC))
        );
    }
    public void onDrop(Event event, Cell itemLoc, Item item) {
        if (itemLoc.getTerrain().is(ETHEREAL) && !(item instanceof Grenade)) {
            event.cancel();
        }
    }
    
    public void onEnter(Event event, Player player, Cell from, Cell to, Direction dir) {
        if (to.getTerrain().is(LAVITIC) && player.is(FIRE_RESISTANT) || 
            to.getTerrain().is(AQUATIC) && player.is(WATER_RESISTANT)) {
            return;
        }
        if (to.getTerrain().not(TRAVERSABLE)) {
            event.cancel();
        }
    }
    public void onExit(Event event, Player player, Cell from, Cell to, Direction dir) {
        if (from.getTerrain().is(LAVITIC) && player.is(FIRE_RESISTANT) || 
            from.getTerrain().is(AQUATIC) && player.is(WATER_RESISTANT)) {
            return;
        }
        // Certain classes like cave entrance and stairs override this very general behavior
        if (from.getTerrain().not(TRAVERSABLE) || dir.isVertical()) {
            event.cancel();
        }
    }
    public void onAgentEnter(Event event, Agent agent, Cell from, Cell to, Direction dir) {
        if (!canEnter(agent, from, to, dir)) {
            event.cancel();
        }
    }
    public void onAgentExit(Event event, Agent agent, Cell from, Cell to, Direction dir) {
        if (!canExit(agent, from, to, dir)) {
            event.cancel();
        }
    }
    public void onFlyOver(Event event, Cell cell, InFlightItem flier) {
        if (cell.getTerrain().not(PENETRABLE)) {
            event.cancel();
        }
    }
    public void onAdjacentTo(Context context, Cell cell) {
    }
    public void onNotAdjacentTo(Context context, Cell cell) {
    }
}
