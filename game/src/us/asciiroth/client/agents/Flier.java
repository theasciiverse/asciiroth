package us.asciiroth.client.agents;

import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Symbol;

/**
 * A marker interface that indicates subclasses are agents that can fly. 
 */
public abstract class Flier extends AbstractAnimatedAgent {

    /**
     * Constructor.
     * @param name
     * @param color
     * @param chanceToHit
     * @param symbol
     */
    protected Flier(String name, Color color, int chanceToHit, Symbol symbol) {
        super(name, 0L, color, chanceToHit, symbol);
    }
}
