package us.asciiroth.client.terrain;

import static us.asciiroth.client.core.Color.BARELY_BUILDING_WALL;
import static us.asciiroth.client.core.Color.BUILDING_FLOOR;
import static us.asciiroth.client.core.Color.NEARBLACK;
import static us.asciiroth.client.core.Flags.PENETRABLE;
import static us.asciiroth.client.core.Flags.TRAVERSABLE;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Effect;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;
import us.asciiroth.client.effects.Open;

/**
 * Floor that has crate boards on it. 
 */
public class Boards extends AbstractTerrain {

    /** Constructor. */
    public Boards() {
        super("Board-Strewn Floor", (PENETRABLE | TRAVERSABLE),
            new Symbol("&ne;", NEARBLACK, null, BARELY_BUILDING_WALL, BUILDING_FLOOR));
    }
    @Override
    public boolean canEnter(Agent agent, Cell cell, Direction direction) {
        return (super.canEnter(agent, cell, direction) && !isOpening(cell));
    }
    @Override
    public void onEnter(Event event, Player player, Cell cell, Direction dir) {
        super.onEnter(event, player, cell, dir);
        if (isOpening(cell)) {
            event.cancel();
        }
    }
    @Override
    public void onAgentEnter(Event event, Agent agent, Cell cell, Direction dir) {
        super.onAgentEnter(event, agent, cell, dir);
        if (isOpening(cell)) {
            event.cancel();
        }
    }
    private boolean isOpening(Cell cell) {
        for (int i=0; i < cell.getEffects().size(); i++) {
            Effect e = cell.getEffects().get(i);
            if (e instanceof Open) {
                return true;
            }
        }
        return false;
    }
    /** Type serializer. */
    public static final Serializer<Boards> SERIALIZER = new TypeOnlySerializer<Boards>() {
        public Boards create(String[] args) {
            return new Boards();
        }
        public String getTag() {
            return "Room Features";
        }        
    };
}
