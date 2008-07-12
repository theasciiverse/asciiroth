package us.asciiroth.client.terrain.compound;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.terrain.Decorator;
import us.asciiroth.client.terrain.Floor;
import us.asciiroth.client.util.Util;

/**
 * When this decorator receives a color event, it destroys the agent at 
 * the given location, if there is one. 
 *
 */
public class AgentDestroyer extends Decorator {

    /**
     * Constructor.
     * @param terrain
     * @param color
     */
    public AgentDestroyer(Terrain terrain, Color color) {
        super(terrain, 0, color);
    }
    public Terrain proxy(Terrain terrain) {
        return new AgentDestroyer(terrain, color);
    }
    @Override
    public void onColorEventInternal(Context ctx, Cell cell) {
        if (cell.getAgent() != null) {
            cell.removeAgent(cell.getAgent());
        }
    }
    
    /** Type serializer. */
    public static final Serializer<AgentDestroyer> SERIALIZER = new BaseSerializer<AgentDestroyer>() {
        public AgentDestroyer create(String[] args) {
            return new AgentDestroyer(unescTerrain(args[1]), Color.byName(args[2]));
        }
        public AgentDestroyer example() {
            return new AgentDestroyer(new Floor(), Color.STEELBLUE);
        }
        public String store(AgentDestroyer ac) {
            return Util.format("AgentDestroyer|{0}|{1}|{2}", esc(ac.terrain), ac.color.getName());
        }
        public String template(String type) {
            return "AgentDestroyer|{terrain}|{color}";
        }
        public String getTag() {
            return "Utility Terrain";
        }
    };
}
