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

import us.asciiroth.client.Registry;
import us.asciiroth.client.agents.Boulder;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.core.TypeOnlySerializer;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.items.Grenade;

/**
 * Impassable but items can be thrown across it. If an item lands such that 
 * it should fall into a pit, it'll disappear. Boulders can be used to "plug" 
 * pits and turn them into passable <code>Floor</code> terrain. 
 */
public class Pit extends LowImpassableTerrain {

    /** Constructor. */
    private Pit() {
        super("Pit", new Symbol("&cup;", Color.NEARBLACK, Color.BLACK)
            .setOutside(Color.BLACK, Color.BUILDING_FLOOR));
    }
    @Override
    public void onEnter(Event event, Agent agent, Cell from, Cell to, Direction dir) {
        if (agent instanceof Boulder) {
            from.removeAgent(agent);
            Terrain floor = (Terrain)Registry.get().getPiece(Floor.class);
            to.setTerrain(floor);
            Events.get().fireMessage(to, "The pit is filled by the boulder");
        } else {
            event.cancel(to, "This pit is too big to cross");
        }
    }
    
    // onDrop() in Impassable cancels the drop, causing things that fly over a pit
    // and then get forced to land there to disappear. That's what we want though
    // we'd like to add a message.
    
    @Override
    public void onDrop(Event event, Cell cell, Item item) {
        // Grenades just blow up.
        if (!(item instanceof Grenade)) {
            // TODO: Language won't support all item names
            event.cancel(cell, "The " + item.getName().toLowerCase() + " falls into the pit");    
        }
    }
    
    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<Pit>() {
        public Pit create(String[] args) {
            return new Pit();
        }
        public String getTag() {
            return "Room Features";
        }
    };
}
