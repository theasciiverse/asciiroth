package us.asciiroth.client.agents;

import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Symbol;

/**
 * Agents that fly. Obviously, their movement is different than agents on
 * the ground, and moving is pretty much what agents do. This could also
 * be a marker interface.
 */
public abstract class Flier extends AbstractAgent {

    /**
     * Constuctor.
     * @param name
     * @param color
     * @param chanceToHit
     * @param symbol
     */
    protected Flier(String name, Color color, int chanceToHit, Symbol symbol) {
        super(name, color, chanceToHit, symbol);
    }
}
