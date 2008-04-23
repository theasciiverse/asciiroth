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
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;

/**
 * A salmon. When eaten (used), heals the player.
 * 
 * heal player, distract agents, heal poison, 
 * make impervious to poisoning. cure fear, cure sadness, 
 * cure hunger, etc. 
 */
public class Salmon extends Fish {

    private Salmon() {
        super("Salmon", new Symbol("&prop;", Color.SALMON));
    }
    
    @Override
    public void onUse(Event event) {
        event.addMessage(event.getBoard().getCurrentCell(), "Yum!");
        event.getPlayer().getBag().remove(this);
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<Salmon>() {
        public Salmon create(String[] args) {
            return new Salmon();
        }
    };
}
