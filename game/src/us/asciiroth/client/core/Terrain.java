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
package us.asciiroth.client.core;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.effects.InFlightItem;

/**
 * Events related to terrain. 
 *
 */
public interface Terrain extends Piece {
    /**
     * Agent attempting to leave the <code>from</code> cell, heading 
     * toward the <code>to</code> cell. If the event is cancelled at 
     * this point, the agent will not be able enter this cell. The 
     * move will be cancelled. This event is fired for the player as
     * well as all other agents.
     * @param event
     * @param agent
     * @param from
     * @param to
     */
    public void onEnter(Event event, Agent agent, Cell from, Cell to);
    /**
     * Agent attempting to exit the <code>from</code> cell, heading 
     * toward the <code>to</code> cell. If the event is cancelled at 
     * this point, the agent will not be able leave this cell. The 
     * move will be cancelled. This event is fired for the playere as
     * well as all other agents
     * @param event
     * @param agent
     * @param from
     * @param to
     */
    public void onExit(Event event, Agent agent, Cell from, Cell to);
    /**
     * Terrain has an item flying over it. If the event is cancelled
     * at this point, the item will fall to the ground on this cell.
     * @param event
     * @param cell
     * @param flier
     */
    public void onFlyOver(Event event, Cell cell, InFlightItem flier);
    /**
     * Item is going to drop onto the terrain at this point. If the event
     * if cancelled at this point, then the item will simply disappear
     * from the board.
     * @param event
     * @param cell
     * @param item
     */
    public void onDrop(Event event, Cell cell, Item item);
    /**
     * Terrain has received a trigger event, probably related to the 
     * firing of a color event on the board. Different terrain behave
     * differently when triggered, most flip between a set of states. 
     * @param cell
     */
    public void onTrigger(Cell cell);
    
}
