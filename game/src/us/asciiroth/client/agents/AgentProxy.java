package us.asciiroth.client.agents;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Symbol;

/**
 * An agent decorator that can be subclassed to alter the behavior or appearance
 * of an agent, usually for a period of time (hence the implementation of the 
 * <code>Animated</code> interface). Examples include paralysis and being turned
 * to stone (or if you prefer, statues that can come to life).
 * <p>
 * TODO: We don't really want an effect here. As elsewhere, we're declaring 
 * effect mostly to get the tick count to start at zero so we can reliably time
 * how long paralyzed is active for. This stand in will actually get serialized
 * because it's an agent.
 *
 */
public abstract class AgentProxy implements Agent, Animated {

    /** The agent being wrapped. */
    protected final Agent agent;
    protected final long attributes;

    /**
     * Constructor.
     * @param agent
     */
    public AgentProxy(Agent agent, long attributes) {
        this.agent = agent;
        this.attributes = attributes;
    }
    public boolean is(long attribute) {
        return (attributes & attribute) == attribute;
    }
    public boolean not(long attribute) {
        return (attributes & attribute) != attribute;
    }
    public String getName() {
        return agent.getName();
    }
    public Color getColor() {
        return agent.getColor();
    }
    public Symbol getSymbol() {
        return agent.getSymbol();
    }
    public Agent getAgent() {
        return agent;
    }
    public boolean isPlayer() {
    	return (agent instanceof Player);
    }
    public boolean canEnter(Direction direction, Cell from, Cell to) {
        return agent.canEnter(direction, from, to);
    }
    public int changeHealth(int value) {
        return agent.changeHealth(value);
    }
    public void onDie(Event event, Cell agentLoc) {
        this.agent.onDie(event, agentLoc);
    }
    public void onHit(Event event, Cell agentLoc, Agent agent, Direction dir) {
        this.agent.onHit(event, agentLoc, agent, dir);
    }
    public void onHitBy(Event event, Cell agentLoc, Agent agent, Direction dir) {
        this.agent.onHitBy(event, agentLoc, agent, dir);
    }
    public void onHitBy(Event event, Cell itemLoc, Item item, Direction dir) {
        this.agent.onHitBy(event, itemLoc, item, dir);
    }
    public void onTick(Context ctx, Cell cell, int tick) {
        if (agent instanceof Animated) {
            ((Animated)agent).onTick(ctx, cell, tick);
        }
    }
}
