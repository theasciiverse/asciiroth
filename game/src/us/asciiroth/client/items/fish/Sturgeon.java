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

import static us.asciiroth.client.core.Color.PLUM;
import static us.asciiroth.client.experimental.Attributes.PARALYSIS_RESISTANT;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;
import us.asciiroth.client.event.Events;

/**
 * When eaten, sturgeon make the player resistant to paralysis attacks. 
 *
 */
public class Sturgeon extends Fish {

    /** Constructor. */
    private Sturgeon() {
        super("Sturgeon", new Symbol("&prop;", PLUM));
    }

    @Override
    public void onUse(Event event) {
        super.onUse(event);
        // Flags flags = event.getPlayer().getFlags();
        Player player = event.getPlayer();
        if (player.is(PARALYSIS_RESISTANT)) {
            Events.get().fireMessage(event.getBoard().getCurrentCell(), 
                "(You can already resist paralysis)");
        } else {
            player.add(PARALYSIS_RESISTANT);
            Events.get().fireMessage(event.getBoard().getCurrentCell(),
                "You feel unstoppable...");
        }
    }
    /** Type serializer. */
    public static final Serializer<Sturgeon> SERIALIZER = new TypeOnlySerializer<Sturgeon>() {
        public Sturgeon create(String[] args) {
            return new Sturgeon();
        }
        public String getTag() {
            return "Fish";
        }
    };
}
