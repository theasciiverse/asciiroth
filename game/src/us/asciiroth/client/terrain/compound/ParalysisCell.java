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
package us.asciiroth.client.terrain.compound;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;
import us.asciiroth.client.effects.InFlightItem;
import us.asciiroth.client.terrain.AbstractTerrain;

/**
 *  A terrain that traps the agent on it. 
 */
public class ParalysisCell extends AbstractTerrain {
    
    ParalysisCell() {
        super("Paralysis Field", new Symbol("&#160;", null, Color.DARKVIOLET));
    }
    public boolean canEnter(Agent agent, Direction direction, Cell from, Cell to) {
        return true;
    }
    public boolean canExit(Agent agent, Direction direction, Cell from, Cell to) {
        return false;
    }
    @Override
    public void onEnter(Event event, Agent agent, Cell from, Cell to) {
        // Only attack-style moves are allowed into a paralysis cell.
        if (to.getAgent() == null) {
            event.cancel();
        }
    }
    @Override
    public void onExit(Event event, Agent agent, Cell from, Cell to) {
        event.cancel(from, "You cannot move!");
    }
    @Override
    public void onFlyOver(Event event, Cell cell, InFlightItem flier) {
        if (flier.getOriginator() == cell.getAgent()) {
            event.cancel("You can't shoot, it'll ricochet!");
        }
    }

    // Cannot use Impassable, because on the outside you want agents to recognize this as 
    // a cell that can be entered and thus, attacked.  
    
    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<ParalysisCell>() {
        public ParalysisCell create(String[] args) {
            return new ParalysisCell();
        }
    };
}
