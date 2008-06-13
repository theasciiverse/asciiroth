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

import static us.asciiroth.client.core.Color.BLACK;
import static us.asciiroth.client.core.Color.BUILDING_FLOOR;
import static us.asciiroth.client.core.Color.WHITE;
import us.asciiroth.client.Registry;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.effects.Open;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.items.Crowbar;
import us.asciiroth.client.util.Util;

import com.google.gwt.user.client.Command;

/**
 * A large box that can be broken open with a large hammer, to reveal an item. 
 * This essentially hides items on the board.
 * <p>
 * TODO: The fact that the crate just disappears is slightly undesirable, compared
 * to the urn, for example.
 * 
 */
public class Crate extends AbstractTerrain {

    private final Item item;
    
    private Crate(Item item) {
        super("Crate", 0L, new Symbol("&#8864;", WHITE, null, BLACK, BUILDING_FLOOR));  // "x"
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
            if (item instanceof Crowbar) {
                openCrate(to);
            } else {
                Events.get().fireMessage(to, "A large crate. It cannot be moved but it could be pried open");
            }
        }
    }
    private void openCrate(final Cell to) {
        // Everything here is actually carefully orchestrated. First we show the 
        // opening effect, then under it we immediately change the terrain so the 
        // crate cannot be triggered multiple times. The rubble terrain keeps the 
        // player out until the animation is done. Then the item and a message are 
        // shown. 
        to.getEffects().add(new Open(new Command() {
            public void execute() {
                if (item != null) {
                    to.getBag().add(item);
                    Events.get().fireMessage(to, Util.indef("You find {0} inside", item));
                } else {
                    Events.get().fireMessage(to, "You find nothing inside the crate"); 
                }
            }
        }));
        to.setTerrain((Terrain)Registry.get().getPiece(Boards.class));
    }
    
    /** Type serializer. */
    public static final Serializer<Crate> SERIALIZER = new BaseSerializer<Crate>() {
        public Crate create(String[] args) {
            return (args.length == 1) ?
                new Crate(null) : new Crate(unescItem(args[1])); 
        }
        public Crate example() {
            return new Crate(null);
        }
        public String store(Crate c) {
            return (c.item == null) ? "Crate" : ("Crate|"+esc(c.item)); 
        }
        public String template(String type) {
            return "Crate|{item}";
        }
        public String getTag() {
            return "Room Features";
        }
    };
}
