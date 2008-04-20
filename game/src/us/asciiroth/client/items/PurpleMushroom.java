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
 * Purple mushrooms heal poisoning (they remove the Poisoned flag when used).
 *
 */
public class PurpleMushroom extends AbstractItem {

    /** Constructor. */
    private PurpleMushroom() {
        super("Purple Mushroom", new Symbol("&#9824;", Color.PURPLE));
    }
    @Override
    public void onUse(Event event) {
        Player player = event.getPlayer();
        if (player.getFlags().not(Flags.POISONED)) {
            event.cancel("Let's not eat strange fungus until we're really desperate, shall we?");
        } else {
            player.getFlags().remove(Flags.POISONED);
            event.addMessage(event.getBoard().getCurrentCell(), "The sick feeling goes away. ");
            player.getBag().remove(this);
        }
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<PurpleMushroom>() {
        public PurpleMushroom create(String[] args) {
            return new PurpleMushroom();
        }
    };
    
}
