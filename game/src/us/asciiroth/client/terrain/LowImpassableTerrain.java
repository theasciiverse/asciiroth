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

import static us.asciiroth.client.experimental.Attributes.AQUATIC;
import static us.asciiroth.client.experimental.Attributes.FIRE_RESISTANT;
import static us.asciiroth.client.experimental.Attributes.FLIER;
import static us.asciiroth.client.experimental.Attributes.LAVITIC;
import static us.asciiroth.client.experimental.Attributes.PLAYER;
import static us.asciiroth.client.experimental.Attributes.WATER_RESISTANT;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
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
     * @param symbol
     */
    LowImpassableTerrain(String name, long attributes, Symbol symbol) {
        super(name, attributes, symbol);
    }
    @Override
    public boolean canEnter(Agent agent, Cell from, Cell to, Direction direction) {
        return (
            (agent.is(FLIER)) || 
            (to.getTerrain().is(LAVITIC) && agent.is(LAVITIC)) ||
            (to.getTerrain().is(AQUATIC) && agent.is(AQUATIC))
        );
    }
    @Override
    public boolean canExit(Agent agent, Cell from, Cell to, Direction direction) {
        return (
            (agent.is(FLIER)) ||
            (from.getTerrain().is(LAVITIC) && agent.is(LAVITIC)) ||
            (from.getTerrain().is(AQUATIC) && agent.is(AQUATIC))
        );
    }
    @Override
    public void onFlyOver(Event event, Cell cell, InFlightItem flier) {
        // No event cancel.
    }
    @Override
    public void onEnter(Event event, Agent agent, Cell from, Cell to, Direction dir) {
        // We know they can enter... we tested the agents beforehand. This is 
        // all that should be necessary. We shouldn't have to cancel the event
        // for anyone.
        if (agent.is(PLAYER)) {
            Player player = event.getPlayer();
            if (player.is(FIRE_RESISTANT) && to.getApparentTerrain().is(LAVITIC)) {
                return;
            } else if (player.is(WATER_RESISTANT) && to.getApparentTerrain().is(AQUATIC)) {
                return;
            }
        } else if (agent.is(FLIER)) {
            return;
        }
        event.cancel();
    }
    @Override
    public void onExit(Event event, Agent agent, Cell from, Cell to, Direction dir) {
        if (agent.is(PLAYER)) {
            Player player = event.getPlayer();
            if (player.is(FIRE_RESISTANT) && from.getApparentTerrain().is(LAVITIC)) {
                return;
            } else if (player.is(WATER_RESISTANT) && from.getApparentTerrain().is(AQUATIC)) {
                return;
            }
        } else if (agent.is(FLIER)) {
            return;
        }
        event.cancel();
    }
}
