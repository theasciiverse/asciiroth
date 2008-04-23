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
 * Killer bee. They have a high range, a small sting, and they die afterward.
 * But, they should come with a hive to replenish them endlessly. :-) 
 *
 */
public class KillerBee extends Flier implements HasColor, Animated {

    private final Color color;

    private KillerBee() {
        super("Killer Bee", 10, new Symbol("a", Color.GOLD).setOutside(Color.DARKGOLDENROD));
        this.color = Color.NONE;
    }
    private KillerBee(Color color) {
        super("Killer Bee", 10, new Symbol("a", Color.GOLD));
        this.color = color;
    }
    public Color getColor() {
        return color;
    }
    public void onTick(Cell cell, int tick) {
        if (tick % 3 == 0) {
            Direction found = AgentUtils.getPathTowardPlayerOrRandom(cell, 49);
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
        Game.get().damage(agentLoc, agent, CombatStats.KILLER_BEE_DAMAGE);
        // TODO: This is truly goofy. Any event with a direction should cough this up. In fact
        // all the relevant cells are derivable from the information in event, and from that,
        // the agent, etc.
        Cell beeCell = agentLoc.getAdjacentCell(event.getDirection().getReverseDirection());
        Game.get().die(beeCell, this);
    }
    @Override
    public void onDie(Event event, Cell agentLoc) {
        event.getBoard().trigger(color);
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<KillerBee>() {
        public KillerBee create(String[] args) {
            return (args.length == 2) ?
                new KillerBee(Color.byName(args[1])) :
                new KillerBee();
        }
        public KillerBee example() {
            return new KillerBee();
        }
        public String store(KillerBee kb) {
            return (kb.color == Color.NONE) ? "KillerBee" : "KillerBee|"+kb.color.getName();
        }
        public String template(String type) {
            return "KillerBee|{color?}";
        }
    };
}
