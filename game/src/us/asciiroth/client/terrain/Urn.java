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
import us.asciiroth.client.effects.InFlightItem;
import us.asciiroth.client.effects.Smash;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.items.Ammunition;
import us.asciiroth.client.items.MeleeWeapon;

import com.google.gwt.user.client.Command;

/**
 * A large urn that can have an item inside it. It can be broken with any weapon
 * or it can be shot at with a ranged weapon of some kind.
 * 
 * TODO: A smash animation would be nice.
 * 
 */
public class Urn extends AbstractTerrain {

    private final Item item;
    
    private Urn(Item item) {
        super("Urn", new Symbol("u", Color.PEACHPUFF, Color.BLACK)
            .setOutside(Color.DARKGOLDENROD, Color.BUILDING_FLOOR));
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
            if (item instanceof MeleeWeapon) {
                smashUrn(to);
            } else {
                Events.get().fireMessage(to, "The urn is too large");
            }
        }
    }
    @Override
    public void onFlyOver(Event event, Cell cell, InFlightItem flier) {
        if (flier.getItem() instanceof Ammunition) {
            event.cancel();
            smashUrn(cell);
        }
    }
    private void smashUrn(final Cell to) {
        final Smash smash = new Smash(symbol, new Command() {
            public void execute() {
                if (item == null) {
                    Events.get().fireMessage(to, "There's nothing inside the urn");
                } else {
                    Events.get().fireMessage(to, "There's a "+item.getName()+" in the urn");
                    to.getBag().add(item);
                }
                to.setTerrain((Terrain)Registry.get().getPiece(Floor.class));
            }
        });
        to.getEffects().add(smash);
    }
    
    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<Urn>() {
        public Urn create(String[] args) {
            return (args.length == 1) ?
                new Urn(null) : new Urn(unescItem(args[1])); 
        }
        public Urn example() {
            return new Urn(null);
        }
        public String store(Urn c) {
            return (c.item == null) ? "Urn" : ("Urn|"+esc(c.item)); 
        }
        public String template(String type) {
            return "Urn|{item}";
        }
        public String getTag() {
            return "Puzzle Terrain";
        }
    };
}
