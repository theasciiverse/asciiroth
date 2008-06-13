package us.asciiroth.client.terrain;

import static us.asciiroth.client.core.Color.LIGHTBLUE;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.effects.InFlightItem;

/**
 * A terrain covered in snow or ice. It wraps another terrain, like a decorator,
 * but its behavior is not an augmentation of the underlying terrain, so it cannot
 * be a subclass of Decorator. Fire causes this piece to thaw out and become the 
 * encompassing terrain. 
 * <p>
 * The appearance isn't perfect... for example, grass ends up darker than rocks, 
 * which it is, but that looks much better when grass is green and rocks are 
 * gray. Also, foreground symbol isn't shown at all.
 * <p>
 * This piece can be considered an experimental failure, basically.
 *
 */
public class Frozen extends AbstractTerrain {

    private final Terrain terrain;
    
    public Frozen(Terrain terrain) {
        super(
            (terrain instanceof WaterBase) ? "Ice" : "Snow", 0L,
            new Symbol("&#160;", 
                null, (terrain instanceof WaterBase) ? 
                    LIGHTBLUE : terrain.getSymbol().getBackground(false).getFrozenColor(),
                null, (terrain instanceof WaterBase) ? 
                    LIGHTBLUE : terrain.getSymbol().getBackground(true).getFrozenColor()));
        this.terrain = terrain;
    }
    public Terrain getTerrain() {
        return terrain;
    }

    public boolean canEnter(Agent agent, Cell from, Cell to, Direction direction) {
        if (terrain instanceof WaterBase) {
            return true;
        }
        // High rocks and similar still block movement.
        return terrain.canEnter(agent, from, to, direction);
    }
    public boolean canExit(Agent agent, Cell from, Cell to, Direction direction) {
        if (terrain instanceof WaterBase) {
            return true;
        }
        // High rocks and similar still block movement
        return terrain.canExit(agent, from, to, direction);
    }
    @Override
    public void onFlyOver(Event event, Cell cell, InFlightItem flier) {
        terrain.onFlyOver(event, cell, flier);
    }

    public static final Serializer<Frozen> SERIALIZER = new BaseSerializer<Frozen>() {
        public Frozen create(String[] args) {
            return new Frozen(unescTerrain(args[1]));
        }
        public Frozen example() {
            return new Frozen(new Water());
        }
        public String store(Frozen f) {
            return "Frozen|"+esc(f.terrain);
        }
        public String template(String type) {
            return "Frozen|{terrain}";
        }
        public String getTag() {
            return "Outside Terrain";
        }
    };
}
