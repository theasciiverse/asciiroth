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

import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Flags;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;

public class Bass extends Fish {

    /** Constructor. */
    private Bass() {
        super("Bass", new Symbol("&prop;", Color.PLUM));
    }

    @Override
    public void onUse(Event event) {
        super.onUse(event);
        Player player = event.getPlayer();
        if (player.getFlags().is(Flags.POISON_RESISTANT)) {
            event.addMessage(event.getBoard().getCurrentCell(), 
                "This fish would impart poison resistance, but you already have this ability");
        } else {
            player.getFlags().add(Flags.POISON_RESISTANT, true);
            event.addMessage(event.getBoard().getCurrentCell(),
                "You feel insanely healthy...");
        }
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<Bass>() {
        public Bass create(String[] args) {
            return new Bass();
        }
    };
}
