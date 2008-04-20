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

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Piece;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;
import us.asciiroth.client.items.RedRing;
import us.asciiroth.client.util.Util;

/** Lava. */
public class Lava extends LowImpassableTerrain {
    
    /** Constructor. */
    private Lava() {
        super("Lava", new Symbol("&#160;", null, Color.LAVA));
    }
    
    @Override
    public void onEnter(Event event, Agent agent, Cell from, Cell to) {
        Player player = event.getPlayer();
        Item item = event.getPlayer().getBag().getSelected();
        if (item instanceof RedRing) {
            String flag = Util.getType(RedRing.class);
            if (player.getFlags().not(flag)) {
                player.getFlags().add(flag, false);
                event.addModalMessage("Ai! Hot! But you can do it! No matter what, don't take that ring off!");
            }
            return;
        }
        super.onEnter(event, agent, from, to);
    }
    
    @Override
    public void onExit(Event event, Agent agent, Cell from, Cell to) {
        Item item = event.getPlayer().getBag().getSelected();
        if (item instanceof RedRing) {
            return;
        }
        super.onExit(event, agent, from, to);
    }
    
    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer() {
        public Piece create(String[] args) {
            return new Lava();
        }
    };
}
