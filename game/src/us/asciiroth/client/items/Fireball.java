package us.asciiroth.client.items;

import us.asciiroth.client.Registry;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;
import us.asciiroth.client.terrain.FlatTerrain;
import us.asciiroth.client.terrain.LowImpassableTerrain;

import com.google.gwt.user.client.Random;

/**
 * 
 */
public class Fireball extends AbstractItem implements Ammunition {

    private static final Symbol[] SYMBOLS = new Symbol[] {
        new Symbol("*", Color.RED),
        new Symbol("*", Color.ORANGE),
        new Symbol("*", Color.RED),
        new Symbol("*", Color.YELLOW)
    };
    private final Fire fire;
    
    /** Constructor. */
    private Fireball() {
        super("Fireball", SYMBOLS[0]);
        this.fire = (Fire)Registry.get().getPiece(Fire.class);
    }
    @Override
    public Symbol getSymbol() {
        return SYMBOLS[Random.nextInt(4)];
    }
    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent) {
        Game.get().damage(agentLoc, agent, CombatStats.FIREBALL_DAMAGE);
    }
    @Override
    public void onThrowEnd(Event event, Cell cell) {
        event.cancel();
        
        // When the fireball hits the edge of the map, I'd prefer it
        // not spread fire everywhere, but I'm not sure how to do that.
        int len = Direction.getAdjacentDirections().size();
        for (int i=0; i < len; i++) {
            Direction dir = Direction.getAdjacentDirections().get(i);
            Cell adj = cell.getAdjacentCell(dir);
            if (adj != null) {
                if (adj.getTerrain() instanceof FlatTerrain || 
                    adj.getTerrain() instanceof LowImpassableTerrain) {
                    adj.getEffects().add(this.fire);    
                }
            }
        }
        cell.getEffects().add(this.fire);
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<Fireball>() {
        public Fireball create(String[] args) {
            return new Fireball();
        }
    };
}
