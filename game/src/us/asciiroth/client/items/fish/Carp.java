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

import static us.asciiroth.client.core.Color.LIGHTCYAN;
import us.asciiroth.client.agents.AgentUtils;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;

/**
 * The most common kind of fish, it heals the player a small amount when eaten.
 *
 */
public class Carp extends Fish {

    /** Constructor. */
    private Carp() {
        super("Carp", new Symbol("&prop;", LIGHTCYAN));
    }

    @Override
    public void onUse(Event event) {
        AgentUtils.heal(event, this, 15);
    }
    /** Type serializer. */
    public static final Serializer<Carp> SERIALIZER = new TypeOnlySerializer<Carp>() {
        public Carp create(String[] args) {
            return new Carp();
        }
        public String getTag() {
            return "Fish";
        }
    };
}
