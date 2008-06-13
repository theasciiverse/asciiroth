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

import static us.asciiroth.client.experimental.Attributes.LAVITIC;
import static us.asciiroth.client.experimental.Attributes.PLAYER;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.items.RedRing;
import us.asciiroth.client.util.Util;

/** 
 * Base class for lava types.
 * 
 */
public class LavaBase extends LowImpassableTerrain {
    
    /**
     * Constructor.
     * @param name
     * @param symbol
     */
    protected LavaBase(String name, Symbol symbol) {
        super(name, LAVITIC, symbol);
    }
    
    @Override
    public boolean canEnter(Agent agent, Cell from, Cell to, Direction direction) {
        return (agent.is(LAVITIC));
    }
    
    @Override
    public boolean canExit(Agent agent, Cell from, Cell to, Direction direction) {
        return (agent.is(LAVITIC));
    }
    
    @Override
    public void onEnter(Event event, Agent agent, Cell from, Cell to, Direction dir) {
        if (agent.is(PLAYER)) {
            Player player = event.getPlayer();
            Item item = player.getBag().getSelected();
            if (item instanceof RedRing) {
                String flag = Util.getType(RedRing.class);
                if (player.getFlags().not(flag)) {
                    player.getFlags().add(flag, false);
                    Events.get().fireModalMessage("Ai! Hot! No matter what, don't take that red ring off!");
                }
                return;
            } else {
                super.onEnter(event, agent, from, to, dir);
            }
        } else if (agent.not(LAVITIC)) {
            super.onEnter(event, agent, from, to, dir);
        }
    }
    
    @Override
    public void onExit(Event event, Agent agent, Cell from, Cell to, Direction dir) {
        if (agent.is(PLAYER)) {
            Item item = event.getPlayer().getBag().getSelected();
            if (item instanceof RedRing) {
                return;
            } else {
                super.onExit(event, agent, from, to, dir);
            }
        } else if (agent.not(LAVITIC)) {
            super.onExit(event, agent, from, to, dir);
        }
    }
}
