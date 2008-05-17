package us.asciiroth.client.agents;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Effect;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;

/**
 * A StandIn decorator that renders the decorated agent paralyzed. 
 * <p>
 * TODO: Test that this can be saved and restored properly.
 */
public class Paralyzed extends StandIn implements Effect {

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
    @Override
    public void onTick(Context ctx, Cell cell, int tick) {
        if (tick <= 40) {
            return;
        }
        // After 40 ticks where the agent gets no onTick method and thus
        // can't move or anything, replace Paralyzed with the original agent.
        cell.setAgent(agent);
    }
    
    /** Type serializer. We do need one because this is an Agent, even though it is 
     * also marked as an effect. TODO: Confusing...
     */
    public static final Serializer SERIALIZER = new BaseSerializer<Paralyzed>() {
        public Paralyzed create(String[] args) {
            return new Paralyzed(unescAgent(args[1]));
        }
        public String store(Paralyzed piece) {
            return "Paralyzed|" + esc(piece.agent);
        }
        public Paralyzed example() {
            return null;
        }
        public String template(String type) {
            return null;
        }
    };
}
