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

import us.asciiroth.client.agents.Flier;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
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
        return (agent instanceof Flier);
    }
    @Override
    public boolean canExit(Agent agent, Cell from, Cell to, Direction direction) {
        return (agent instanceof Flier);
    }
    @Override
    public void onFlyOver(Event event, Cell cell, InFlightItem flier) {
        // No event cancel.
    }
    @Override
    public void onEnter(Event event, Agent agent, Cell from, Cell to, Direction dir) {
        // Fliers can go over low impassable terrain, others cannot.
        if (!(agent instanceof Flier)) {
            super.onEnter(event, agent, from, to, dir);    
        }
    }
    @Override
    public void onExit(Event event, Agent agent, Cell from, Cell to, Direction dir) {
        // Fliers can go over low impassable terrain, others cannot.
        if (!(agent instanceof Flier)) {
            super.onExit(event, agent, from, to, dir);
        }
    }
}
