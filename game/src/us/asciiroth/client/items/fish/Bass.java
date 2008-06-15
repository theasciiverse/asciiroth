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
import static us.asciiroth.client.experimental.Attributes.POISONED;
import static us.asciiroth.client.experimental.Attributes.POISON_RESISTANT;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;
import us.asciiroth.client.event.Events;

/**
 * When eaten, makes the player resistant to poisoning.
 *
 */
public class Bass extends Fish {

    /** Constructor. */
    private Bass() {
        super("Bass", new Symbol("&prop;", PLUM));
    }

    @Override
    public void onUse(Event event) {
        super.onUse(event);
        Player player = event.getPlayer();
        // Flags flags = event.getPlayer().getFlags();
        if (player.is(POISON_RESISTANT)) {
            Events.get().fireMessage(event.getBoard().getCurrentCell(), 
                "This fish would impart poison resistance, but you already have this ability");
        } else {
            player.remove(POISONED);
            player.add(POISON_RESISTANT);
            Events.get().fireMessage(event.getBoard().getCurrentCell(),
                "You feel insanely healthy...");
        }
    }
    /** Type serializer. */
    public static final Serializer<Bass> SERIALIZER = new TypeOnlySerializer<Bass>() {
        public Bass create(String[] args) {
            return new Bass();
        }
        public String getTag() {
            return "Fish";
        }
    };
}
