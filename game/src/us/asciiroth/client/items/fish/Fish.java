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

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Flags;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.items.AbstractItem;

/**
 * A marker type to weed fish out of the map editor.
 *
 */
public abstract class Fish extends AbstractItem {

    Fish(String name, Symbol symbol) {
        super(name, symbol);
    }
    /*
    @Override
    public void onUse(Event event) {
        Player player = event.getPlayer();
        event.addMessage(event.getBoard().getCurrentCell(), "Yum!");
        player.getBag().remove(this);
        
        int currentValue = player.changeHealth(0);
        if (player.getFlags().is(Flags.POISONED)) {
            event.cancel("Eating the fish won't heal you, because you're poisoned.");
        } else if (currentValue < Player.MAX_HEALTH){
            int newValue = player.changeHealth(5);
            event.addMessage(event.getBoard().getCurrentCell(), 
                "Healed " + (newValue-currentValue) + " points.");
            player.getBag().remove(this);
        }
        
        event.getPlayer().changeHealth(5);
    }
    */
    @Override
    public void onHit(Event event, Cell cell, Agent agent) {
        Game.get().damage(cell, agent, CombatStats.FISH_DAMAGE);
    }
}
