package us.asciiroth.client.agents;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Effect;
import us.asciiroth.client.core.Symbol;

/**
 * A StandIn decorator that renders the decorated agent paralyzed. 
 * <p>
 * TODO: Test that this can be saved and restored properly.
 * TODO: Why is this Effect and not Animated? Simply because we need
 * the timeline to start at zero. Revise Animated so this no longer
 * has to be the case.
 */
public class Paralyzed extends AgentProxy implements Effect {

    private final Symbol symbol;
    
    /**
     * Constructor.
     * @param agent
     */
    public Paralyzed(Agent agent) {
        super(agent);
        Symbol sym = agent.getSymbol();
        this.symbol = new Symbol(sym.getEntity(), sym.getColor(false), Color.DARKVIOLET)
            .setOutside(sym.getColor(true), Color.DARKVIOLET);
    }
    @Override
    public Symbol getSymbol() {
        return symbol;
    }
    public boolean isTransient() {
        return false;
    }
    public boolean isAboveAgent() {
        return false;
    }
    @Override
    public void onTick(Context ctx, Cell cell, int tick) {
        if (tick <= 40) {
            return;
        }
        // After 40 ticks where the agent gets no onTick method and thus
        // can't move or anything, replace Paralyzed with the original agent.
        cell.setAgent(agent);
    }
}
