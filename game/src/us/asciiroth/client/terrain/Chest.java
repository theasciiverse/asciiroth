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

import static us.asciiroth.client.core.Color.BUILDING_FLOOR;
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
import us.asciiroth.client.event.Events;
import us.asciiroth.client.items.Key;
import us.asciiroth.client.util.Util;

/**
 * A box that can only be opened with a key of the appropriate color.
 * 
 */
public class Chest extends AbstractTerrain {

    private final Item item;
    
    private Chest(Item item, Color color) {
        super(color.getName() + " Chest", 0L, color, new Symbol("x", color, null, color, BUILDING_FLOOR));
        this.item = item;
    }
    public boolean canEnter(Agent agent, Cell from, Cell to, Direction direction) {
        return false;
    }
    public boolean canExit(Agent agent, Cell from, Cell to, Direction direction) {
        return false;
    }
    @Override
    public void onEnter(Event event, Agent agent, Cell from, Cell to, Direction dir) {
        event.cancel();
        if (agent == event.getPlayer()) {
            Item item = event.getPlayer().getBag().getSelected();
            if (item instanceof Key) {
                if (item.getColor() == this.color) {
                    if (this.item == null) {
                        Events.get().fireMessage(to, "You unlock the chest, but it is empty");                    
                        to.setTerrain((Terrain)Registry.get().getPiece(Floor.class));
                    } else {
                        Events.get().fireMessage(to, "You unlock the chest, and find a "+this.item.getName()+" inside");
                        to.getBag().add(this.item);
                        to.setTerrain((Terrain)Registry.get().getPiece(Floor.class));
                    }
                } else {
                    Events.get().fireMessage(to, "The key is not the right color");
                }
            } else {
                Events.get().fireMessage(to, "A large locked chest blocks your way");
            }
        }
    }

    /** Type serializer. */
    public static final Serializer<Chest> SERIALIZER = new BaseSerializer<Chest>() {
        public Chest create(String[] args) {
            return (args.length == 2) ?
                new Chest(null, Color.byName(args[1])) :
                new Chest(unescItem(args[1]), Color.byName(args[2]));
        }
        public Chest example() {
            return new Chest(null, Color.STEELBLUE);
        }
        public String store(Chest c) {
            return (c.item == null) ?
                "Chest|" + c.color.getName() :
                Util.format("Chest|{0}|{1}", esc(c.item), c.color.getName());
        }
        public String template(String type) {
            return "Chest|{item?}|{color}";
        }
        public String getTag() {
            return "Room Features";
        }
    };
}
