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

import static us.asciiroth.client.core.Color.PURPLE;
import us.asciiroth.client.agents.AgentUtils;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;

/**
 * Purple mushrooms heal poisoning.
 *
 */
public class PurpleMushroom extends AbstractItem {

    /** Constructor. */
    private PurpleMushroom() {
        super("Purple Mushroom", 0L, new Symbol("&#9824;", PURPLE));
    }
    @Override
    public void onUse(Event event) {
        AgentUtils.curePoison(event, this);
    }
    /** Type serializer. */
    public static final Serializer<PurpleMushroom> SERIALIZER = new TypeOnlySerializer<PurpleMushroom>() {
        public PurpleMushroom create(String[] args) {
            return new PurpleMushroom();
        }
        public String getTag() {
            return "Power-Ups";
        }
    };
    
}
