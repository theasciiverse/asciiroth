package us.asciiroth.client.terrain;

import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Symbol;

public abstract class AbstractAnimatedTerrain extends AbstractTerrain implements Animated {

	public AbstractAnimatedTerrain(String name, long flags, Color color, Symbol symbol) {
		super(name, flags, color, symbol);
	}

	public AbstractAnimatedTerrain(String name, long flags, Symbol symbol) {
		super(name, flags, symbol);
	}

	public boolean randomSeed() {
		return true;
	}
}
