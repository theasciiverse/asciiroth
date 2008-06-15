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

import static us.asciiroth.client.core.Flags.AQUATIC;
import static us.asciiroth.client.core.Flags.FIRE_RESISTANT;
import static us.asciiroth.client.core.Flags.LAVITIC;
import static us.asciiroth.client.core.Flags.PENETRABLE;
import static us.asciiroth.client.core.Flags.WATER_RESISTANT;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.effects.InFlightItem;

/**
 * An impassable but low terrain like sky, lava or water, that objects can be 
 * thrown over. <em>Items that land on this kind of terrain disappear.</em> 
 *
 */
public abstract class LowImpassableTerrain extends Impassable {
    
    /**
     * Constructor.
     * @param name
     * @param flags
     * @param symbol
     */
    LowImpassableTerrain(String name, long flags, Symbol symbol) {
        super(name, flags | PENETRABLE, symbol);
    }
    @Override
    public void onFlyOver(Event event, Cell cell, InFlightItem flier) {
        // No event cancel.
    }
    @Override
    public void onEnter(Event event, Player player, Cell from, Cell to, Direction dir) {
        if ((player.is(FIRE_RESISTANT) && to.getApparentTerrain().is(LAVITIC)) ||
            (player.is(WATER_RESISTANT) && to.getApparentTerrain().is(AQUATIC)) ) {
            return;
        }
        event.cancel();
    }
    @Override
    public void onExit(Event event, Player player, Cell from, Cell to, Direction dir) {
        if ((player.is(FIRE_RESISTANT) && to.getApparentTerrain().is(LAVITIC)) ||
            (player.is(WATER_RESISTANT) && to.getApparentTerrain().is(AQUATIC)) ) {
            return;
        }
        event.cancel();
    }
}
