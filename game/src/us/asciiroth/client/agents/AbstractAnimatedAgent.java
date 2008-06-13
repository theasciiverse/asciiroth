package us.asciiroth.client.agents;

import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Symbol;

public abstract class AbstractAnimatedAgent extends AbstractAgent implements Animated {

	
	public AbstractAnimatedAgent(String name, long attributes, Color color, int chanceToHit, Symbol symbol) {
		super(name, attributes, color, chanceToHit, symbol);
	}

	public boolean randomSeed() {
		return true;
	}

}
