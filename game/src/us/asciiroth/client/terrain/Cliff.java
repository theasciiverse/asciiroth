package us.asciiroth.client.terrain;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.util.Util;

/**
 * Creates a cliff-like version of the terrain where the only way to enter or 
 * exist, is via another cell that has the decorated terrain.
 * @author adark
 *
 */
public class Cliff extends Decorator {

    /**
     * Constructor.
     * @param terrain
     */
    public Cliff(Terrain terrain) {
        super(terrain);
    }
    @Override
    public boolean canEnter(Agent agent, Direction direction, Cell from, Cell to) {
        boolean b = super.canEnter(agent, direction, from, to);
        if (b) {
            b = (from.getApparentTerrain() != this.terrain);
        }
        return b;
    }
    @Override
    public boolean canExit(Agent agent, Direction direction, Cell from, Cell to) {
        boolean b = super.canExit(agent, direction, from, to);
        if (b) {
            b = (from.getApparentTerrain() != this.terrain);
        }
        return b;
    }
    @Override
    public void onEnterInternal(Event event, Agent agent, Cell from, Cell to) {
        if (from.getApparentTerrain() != this.terrain) {
            event.cancel("It's too steep to climb up here.");
        }
    }
    @Override
    public void onExitInternal(Event event, Agent agent, Cell from, Cell to) {
        if (to.getApparentTerrain() != this.terrain) {
            event.cancel("It's too steep to climb down here.");
        }
    }
    
    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<Cliff>() {
        public Cliff create(String[] args) {
            Terrain terrain = unescTerrain(args[1]);
            return new Cliff(terrain);
        }
        public Cliff example() {
            return new Cliff(new Floor());
        }
        public String store(Cliff cliff) {
            String terrain = esc(cliff.getProxiedTerrain());
            return Util.format("Cliff|{0}", terrain);
        }
        public String template(String type) {
            return "Cliff|{terrain}";
        }
        
    };
    
}
