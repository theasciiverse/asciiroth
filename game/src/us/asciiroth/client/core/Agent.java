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

/**
 * Interface for pieces that exclusively occupy a cell. There can only be 
 * one agent in a cell at a time, although not all agents are animate and 
 * move around. Things that are usefully placed "on" different kinds of terrain
 * can be modeled as agents. 
 *  
 */
public interface Agent extends Piece {
    
    /**
     * For the player, this method indicates an amount of damage to take
     * and returns the current health of the player after being damaged. For
     * other agents, the value is an adjustment to the percentage chance that
     * the agent will survive an attack (it's all or nothing for agents). The
     * better the weapon, the lower (even into the negatives) the value.
     * @param value     the damage to take or the adjustment to the percentage 
     *                  chance of survival.
     * @return          returns the current health of the agent, 0 for non-player
     *                  agents when they have been killed.
     */
    public int damage(int value);
    
    /**
     * Fired when this agent collides with the player (although it is 
     * modeled as any agent, in fact it currently only fires if the agent
     * is the player, and can safely be assumed to be the player). 
     * 
     * @param event
     * @param agentLoc
     * @param agent
     */
    public void onHit(Event event, Cell agentLoc, Agent agent);
    
    /**
     * Called on this agent when another agent collides with it (when an agent 
     * is touched by an item, the item receives an onTouch event). Typically
     * the move event will be cancelled in this method, unless this agent 
     * moves itself out of the way, such as boulders attempt to do. 
     *  
     * @param event
     * @param agentLoc
     * @param agent
     */
    public void onTouchedBy(Event event, Cell agentLoc, Agent agent);
    
    /**
     * Called on this agent when another item collides with it by being thrown.
     * Cancelling the event in this method will cause the item to "bounce back" 
     * into the cell from which it came, and then land on the ground. If the 
     * agent never moves, let the item bounce back or it'll effectively disappear
     * under the agent. Or if the agent just seems "big", like a boulder. 
     * @param event
     * @param itemLoc
     * @param item
     */
    public void onTouchedBy(Event event, Cell itemLoc, Item item);
}
