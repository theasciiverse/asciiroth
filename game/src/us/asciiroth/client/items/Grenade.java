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

/**
 * A grenade that can be thrown and that explodes just like a fireball. 
 * In fact the code is virtuall the same and the Fireball probably ought
 * to subclass grenade to add animation.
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
                // TODO: this terrain/apparent terrain stuff sure is going to be buggy.
                if (adj.getApparentTerrain() instanceof FlatTerrain || 
                    adj.getApparentTerrain() instanceof LowImpassableTerrain) {
                    adj.getEffects().add(this.fire);    
                }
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
