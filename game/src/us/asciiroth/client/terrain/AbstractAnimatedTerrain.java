package us.asciiroth.client.terrain;

import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Symbol;

public abstract class AbstractAnimatedTerrain extends AbstractTerrain implements Animated {

	public AbstractAnimatedTerrain(String name, long attributes, Color color, Symbol symbol) {
		super(name, attributes, color, symbol);
	}

	public AbstractAnimatedTerrain(String name, long attributes, Symbol symbol) {
		super(name, attributes, symbol);
	}

	public boolean randomSeed() {
		return true;
	}
}
