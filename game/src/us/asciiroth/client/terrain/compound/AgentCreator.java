package us.asciiroth.client.terrain.compound;

import us.asciiroth.client.agents.Triffid;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.terrain.Decorator;
import us.asciiroth.client.terrain.Floor;
import us.asciiroth.client.util.Util;

/**
 * When this decorator receives a color event, it creates an agent at this 
 * location, <em>if</em> an agent is not already located on the given cell.
 *
 */
public class AgentCreator extends Decorator {

    private final Agent agent;
    
    /**
     * Constructor.
     * @param terrain
     * @param color
     * @param agent
     */
    public AgentCreator(Terrain terrain, Color color, Agent agent) {
        super(terrain, 0L, color);
        this.agent = agent;
    }
    public Terrain proxy(Terrain terrain) {
        return new AgentCreator(terrain, color, agent);
    }
    @Override
    public void onColorEventInternal(Context ctx, Cell cell) {
        if (cell.getAgent() == null) {
            cell.setAgent(this.agent);
        }
    }
    
    /** Type serializer. */
    public static final Serializer<AgentCreator> SERIALIZER = new BaseSerializer<AgentCreator>() {
        public AgentCreator create(String[] args) {
            return new AgentCreator(unescTerrain(args[1]), Color.byName(args[2]), unescAgent(args[3]));
        }
        public AgentCreator example() {
            return new AgentCreator(new Floor(), Color.STEELBLUE, new Triffid(Color.NONE));
        }
        public String store(AgentCreator ac) {
            return Util.format("AgentCreator|{0}|{1}|{2}", esc(ac.terrain), ac.color.getName(), esc(ac.agent));
        }
        public String template(String type) {
            return "AgentCreator|{terrain}|{color}|{agent}";
        }
        public String getTag() {
            return "Utility Terrain";
        }
    };
}
