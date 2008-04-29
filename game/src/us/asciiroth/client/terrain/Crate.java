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
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.items.BigHammer;

/**
 * A large box that can be broken open with a large hammer, to reveal an item. 
 * This essentially hides items on the board.
 * 
 */
public class Crate extends AbstractTerrain {

    private final Item item;
    
    private Crate(Item item) {
        super("Crate", new Symbol("x", Color.WHITE)
            .setOutside(Color.BLACK, Color.BUILDING_FLOOR));
        this.item = item;
    }
    public boolean canEnter(Agent agent, Direction direction, Cell from, Cell to) {
        return false;
    }
    public boolean canExit(Agent agent, Direction direction, Cell from, Cell to) {
        return false;
    }
    @Override
    public void onEnter(Event event, Agent agent, Cell from, Cell to) {
        event.cancel();
        if (agent == event.getPlayer()) {
            Item item = event.getPlayer().getBag().getSelected();
            if (item instanceof BigHammer) {
                if (this.item == null) {
                    event.addMessage(to, "You smash open the crate, but nothing is inside it");                    
                    to.setTerrain((Terrain)Registry.get().getPiece(Floor.class));
                } else {
                    event.addMessage(to, "You smash open the crate and find a "+this.item.getName()+" inside");
                    to.getBag().add(this.item);
                    to.setTerrain((Terrain)Registry.get().getPiece(Floor.class));
                }
            } else {
                event.addMessage(to, "A large crate... it's not movable");
            }
        }
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<Crate>() {
        public Crate create(String[] args) {
            if (args.length == 1) {
                return new Crate(null);
            }
            Item item = unescItem(args[1]);
            return new Crate(item);
        }
        public Crate example() {
            return new Crate(null);
        }
        public String store(Crate c) {
            if (c.item == null) {
                return "Crate";
            }
            String item = esc(c.item);
            return "Crate|"+item;
        }
        public String template(String type) {
            return "Crate|{item}";
        }
    };
}
