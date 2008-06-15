/**
 * Copyright 2008 Alx Dark
 * 
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *     http://www.apache.org/licenses/LICENSE-2.0
 *     
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.    
 */
package us.asciiroth.client.terrain;

import static us.asciiroth.client.core.Flags.TRAVERSABLE;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Symbol;

/**
 * A terrain where you can't go up or down, which is most terrains. Most
 * simple terrain you can pass through can just extend this class.
 */
public abstract class FlatTerrain extends AbstractTerrain {
    /**
     * Constructor.
     * @param name
     * @param flags
     * @param symbol
     */
    public FlatTerrain(String name, long flags, Symbol symbol) {
        super(name, (flags | TRAVERSABLE), symbol);
    }
    /**
     * Constructor.
     * @param name
     * @param flags
     * @param color
     * @param symbol
     */
    public FlatTerrain(String name, long flags, Color color, Symbol symbol) {
        super(name, flags, color, symbol);
    }
    @Override
    public boolean canEnter(Agent agent, Cell from, Cell to, Direction direction) {
        return (to.getTerrain().is(TRAVERSABLE));
    }
    @Override
    public boolean canExit(Agent agent, Cell from, Cell to, Direction direction) {
        return (from.getTerrain().is(TRAVERSABLE));
    }
    @Override
    public void onExit(Event event, Agent agent, Cell from, Cell to, Direction dir) {
        if (dir.isVertical() && from.getTerrain().is(TRAVERSABLE)) {
            event.cancel();
        }
    }
}
