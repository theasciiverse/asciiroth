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
package us.asciiroth.client.items;

import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Flags;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;

/**
 * An item that will heal the player if used.
 */
public class Healer extends AbstractItem {
    
    /** Constructor. */
    private Healer() {
        super("Healer", new Symbol("&#9829;", Color.RED));
    }
    @Override
    public void onUse(Event event) {
        Player player = event.getPlayer();
        int currentValue = player.changeHealth(0);
        if (player.getFlags().is(Flags.POISONED)) {
            event.cancel("You can't heal, you're poisoned.");
        } else if (currentValue == Player.MAX_HEALTH) {
            event.cancel("You're at full health already; let's skip it.");
        } else {
            int newValue = player.changeHealth(50);
            event.addMessage(event.getBoard().getCurrentCell(), 
                "Healed " + (newValue-currentValue) + " points.");
            player.getBag().remove(this);
        }
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<Healer>() {
        public Healer create(String[] args) {
            return new Healer();
        }
    };
}
