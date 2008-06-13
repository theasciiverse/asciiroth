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
package us.asciiroth.client.items.fish;

import static us.asciiroth.client.experimental.Attributes.NOT_EDITABLE;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.items.AbstractItem;

import com.google.gwt.user.client.Random;

/**
 * A marker type to weed fish out of the map editor.
 *
 */
public abstract class Fish extends AbstractItem {

    private static final String[] RESPONSES = new String[] {
        "You eat it. Yum! ", "You eat it. It's... raw. ", "You eat it. Floppy, but satisfying. ", 
        "You eat it. You know, it's not so bad! "
    };
    Fish(String name, Symbol symbol) {
        super(name, NOT_EDITABLE, symbol);
    }
    @Override
    public void onUse(Event event) {
        Events.get().fireMessage(event.getBoard().getCurrentCell(), RESPONSES[Random.nextInt(RESPONSES.length)]);
        event.getPlayer().getBag().remove(this);
    }
    @Override
    public void onHit(Event event, Cell cell, Agent agent) {
        Game.get().damage(cell, agent, CombatStats.FISH_DAMAGE);
    }
}
