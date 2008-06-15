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

import static us.asciiroth.client.core.Color.SILVER;
import static us.asciiroth.client.experimental.Attributes.THEFT_RESISTANT;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;
import us.asciiroth.client.event.Events;

/**
 * When eaten, trout make the player resistant to theft attacks. 
 *
 */
public class Trout extends Fish {

    /** Constructor. */
    private Trout() {
        super("Trout", new Symbol("&prop;", SILVER));
    }

    @Override
    public void onUse(Event event) {
        super.onUse(event);
        // Flags flags = event.getPlayer().getFlags();
        Player player = event.getPlayer();
        if (player.is(THEFT_RESISTANT)) {
            Events.get().fireMessage(event.getBoard().getCurrentCell(), 
                "(You are already theft resistant)");
        } else {
            player.add(THEFT_RESISTANT);
            Events.get().fireMessage(event.getBoard().getCurrentCell(), "You feel untouchable...");
        }
    }
    /** Type serializer. */
    public static final Serializer<Trout> SERIALIZER = new TypeOnlySerializer<Trout>() {
        public Trout create(String[] args) {
            return new Trout();
        }
        public String getTag() {
            return "Fish";
        }
    };
}
