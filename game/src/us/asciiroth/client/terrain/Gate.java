package us.asciiroth.client.terrain;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.State;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.Terrain;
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
        super("Gate", state.isOff() ?
            new Symbol("#", Color.WHITE).setOutside(Color.BLACK) : 
            new Symbol("#", Color.NEARBLACK).setOutside(Color.BUILDING_WALL)
        );
        this.state = state;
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
            if (from.containsPlayer()) {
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
    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<Gate>() {
        public Gate create(String[] args) {
            return new Gate(State.byName(args[1]));
        }
        public Gate example() {
            return new Gate(State.ON);
        }
        public String getTag() {
            return "Puzzle Terrain";
        }
        public String store(Gate g) {
            return "Gate|"+g.state.getName();
        }
        public String template(String type) {
            return "Gate|{state}";
        }
    };
    
}
