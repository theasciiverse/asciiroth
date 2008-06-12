package us.asciiroth.client.terrain;

import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Symbol;

public abstract class AbstractAnimatedTerrain extends AbstractTerrain implements Animated {

	public AbstractAnimatedTerrain(String name, Color color, Symbol symbol) {
		super(name, color, symbol);
	}

	public AbstractAnimatedTerrain(String name, Symbol symbol) {
		super(name, symbol);
	}

	public boolean randomSeed() {
		return true;
	}
}
