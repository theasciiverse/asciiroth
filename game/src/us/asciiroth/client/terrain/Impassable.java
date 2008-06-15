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

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.effects.InFlightItem;
import us.asciiroth.client.items.Grenade;

/**
 * A terrain that is impassable. Items cannot be thrown across it.
 * The funny thing now about this super class is what it does not do,
 * which is set TRAVERSABLE or PENETRABLE, yet it does cancel events
 * and the failure to call super implementation methods means that this
 * is currently necessary.
 *
 */
public abstract class Impassable extends AbstractTerrain {

    /**
     * Constructor.
     * @param name
     * @param flags
     * @param symbol
     */
    protected Impassable(String name, long flags, Symbol symbol) {
        super(name, flags, symbol);
    }
    /**
     * Constructor
     * @param name
     * @param flags
     * @param color
     * @param symbol
     */
    protected Impassable(String name, long flags, Color color, Symbol symbol) {
        super(name, flags, color, symbol);
    }
    @Override
    public void onEnter(Event event, Player player, Cell from, Cell to, Direction dir) {
        event.cancel();
    }
    @Override
    public void onExit(Event event, Player player, Cell from, Cell to, Direction dir) {
        event.cancel();
    }
    @Override
    public void onFlyOver(Event event, Cell cell, InFlightItem flier) {
        event.cancel();
    }
    @Override
    public void onDrop(Event event, Cell cell, Item item) {
        // These do explode as normal, they don't just fall into the water
        // or lava or whatever.
        if (!(item instanceof Grenade)) {
            event.cancel();
        }
    }
}
