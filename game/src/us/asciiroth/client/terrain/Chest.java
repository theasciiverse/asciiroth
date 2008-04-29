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
import us.asciiroth.client.core.HasColor;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.items.Key;
import us.asciiroth.client.util.Util;

/**
 * A box that can only be opened with a key of the appropriate color.
 * 
 */
public class Chest extends AbstractTerrain implements HasColor {

    private final Item item;
    private final Color color;
    
    private Chest(Item item, Color color) {
        super(color.getName() + " Chest", new Symbol("x", color).setOutside(color, Color.BUILDING_FLOOR));
        this.item = item;
        this.color = color;
    }
    public Color getColor() {
        return this.color;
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
            if (item instanceof Key) {
                if (color == ((HasColor)item).getColor()) {
                    if (this.item == null) {
                        event.addMessage(to, "You unlock the chest, but it is empty");                    
                        to.setTerrain((Terrain)Registry.get().getPiece(Floor.class));
                    } else {
                        event.addMessage(to, "You unlock the chest, and find a "+this.item.getName()+" inside");
                        to.getBag().add(this.item);
                        to.setTerrain((Terrain)Registry.get().getPiece(Floor.class));
                    }
                } else {
                    event.addMessage(to, "The key is not the right color");
                }
            } else {
                event.addMessage(to, "A large locked chest blocks your way");
            }
        }
    }

    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<Chest>() {
        public Chest create(String[] args) {
            if (args.length == 2) {
                return new Chest(null, Color.byName(args[1]));
            }
            Item item = unescItem(args[1]);
            return new Chest(item, Color.byName(args[2]));
        }
        public Chest example() {
            return new Chest(null, Color.STEELBLUE);
        }
        public String store(Chest c) {
            if (c.item == null) {
                return "Chest|" + c.color.getName();
            }
            return Util.format("Chest|{0}|{1}", esc(c.item), c.color.getName());
        }
        public String template(String type) {
            return "Chest|{item}|{color?}";
        }
    };
}
