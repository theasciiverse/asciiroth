package us.asciiroth.client.terrain;

import static us.asciiroth.client.core.Color.BLACK;
import static us.asciiroth.client.core.Color.BUILDING_FLOOR;
import static us.asciiroth.client.core.Color.BUILDING_WALL;
import static us.asciiroth.client.core.Color.NEARBLACK;
import static us.asciiroth.client.core.Color.WHITE;
import static us.asciiroth.client.experimental.Attributes.PLAYER;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.State;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.effects.InFlightItem;
import us.asciiroth.client.event.Events;

/**
 * A gate. Agents (all agents, not just the player) can move through a gate straight on,
 * but must stop to open it first.
 */
public class Gate extends FlatTerrain {

    private final State state; 
    
    /**
     * Constructor.
     * @param state
     */
    public Gate(State state) {
        super("Gate", 0L, state.isOff() ?
            new Symbol("#", WHITE, null, BLACK, BUILDING_FLOOR) : 
            new Symbol("#", NEARBLACK, null, BUILDING_WALL, BUILDING_FLOOR)
        );
        this.state = state;
    }
    @Override
    public boolean canEnter(Agent agent, Cell from, Cell to, Direction direction) {
        return (!direction.isDiagonal());
    }
    @Override
    public boolean canExit(Agent agent, Cell from, Cell to, Direction direction) {
        return (!direction.isDiagonal());
    }
    @Override
    public void onEnter(Event event, Agent agent, Cell from, Cell to, Direction dir) {
        if (dir.isDiagonal()) {
            event.cancel();
        }
        if (!event.isCancelled() && state == State.OFF) {
            Terrain t = TerrainUtils.getTerrainOtherState(this, state);
            to.setTerrain(t);
            event.cancel();
            if (agent.is(PLAYER)) {
                Events.get().fireMessage(to, "You open the gate");    
            }
        }
    }
    @Override
    public void onExit(Event event, Agent agent, Cell from, Cell to, Direction dir) {
        super.onExit(event, agent, from, to, dir);
        if (dir.isDiagonal()) {
            event.cancel();
        }
        if (!event.isCancelled()) {
            Terrain t = TerrainUtils.getTerrainOtherState(this, state);
            from.setTerrain(t);
        }
    }
    @Override
    public void onFlyOver(Event event, Cell cell, InFlightItem flier) {
        if (flier.getDirection().isDiagonal()) {
            event.cancel();
        }
    }
    /** Type serializer. */
    public static final Serializer<Gate> SERIALIZER = new BaseSerializer<Gate>() {
        public Gate create(String[] args) {
            return new Gate(State.byName(args[1]));
        }
        public Gate example() {
            return new Gate(State.ON);
        }
        public String getTag() {
            return "Room Features";
        }
        public String store(Gate g) {
            return "Gate|"+g.state.getName();
        }
        public String template(String type) {
            return "Gate|{state}";
        }
    };
    
}
