package us.asciiroth.client.agents;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.HasColor;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;

/**
 * Farthapod. Small bug thing, small bite, they come with nests and a good 
 * attention span, very annoying.
 *
 */
public class Farthapod extends AbstractAgent implements HasColor, Animated {

    private final Color color;

    private Farthapod() {
        this(Color.NONE);
    }
    private Farthapod(Color color) {
        super("Farthapod", CombatStats.FARTHAPOD_CTBH, 
            new Symbol("&curren;", Color.SILVER).setOutside(Color.DARKSLATEBLUE));
        this.color = color;
    }
    public Color getColor() {
        return color;
    }
    public void onTick(Cell cell, int tick) {
        if (tick % 5 == 0) {
            Direction found = AgentUtils.getPathTowardPlayerOrRandom(cell, 7);
            Event event = Game.get().createEvent(found, false);
            Game.get().agentMove(event, cell, this);
        }
    }
    @Override
    public void onHitBy(Event event, Cell agentLoc, Agent agent) {
        event.cancel();
    }
    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent) {
        Game.get().damage(agentLoc, agent, CombatStats.FARTHAPOD_DAMAGE);
    }
    @Override
    public void onDie(Event event, Cell agentLoc) {
        event.getBoard().trigger(color);
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<Farthapod>() {
        public Farthapod create(String[] args) {
            return (args.length == 2) ?
                new Farthapod(Color.byName(args[1])) :
                new Farthapod();
        }
        public Farthapod example() {
            return new Farthapod();
        }
        public String store(Farthapod f) {
            return (f.color == Color.NONE) ? "Farthapod" : "Farthapod|"+f.color.getName();
        }
        public String template(String type) {
            return "Farthapod|{color?}";
        }
    };
}
