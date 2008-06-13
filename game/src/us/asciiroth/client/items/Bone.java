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

import static us.asciiroth.client.core.Color.BLACK;
import static us.asciiroth.client.core.Color.WHITE;
import static us.asciiroth.client.experimental.Attributes.PLAYER;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;

import com.google.gwt.user.client.Random;

/**
 * A bone. The only thing interesting about bones is that many creatures
 * would rather eat a bone than eat the player. And indeed, they eventually
 * will, and then they'll resume their normal targeting.
 *
 */
public class Bone extends AbstractItem {
    /**
     * Constructor.
     *
     */
    public Bone() {
        super("Bone", 0L, new Symbol("&iota;", WHITE, null, BLACK, null));
    }
    @Override
    public void onSteppedOn(Event event, Cell agentLoc, Agent agent) {
        // I mean, the player doesn't eat bones... but everyone else does. 
        // Wierdly... in reality only agents that like to eat bones should
        // be eating the bones... but there's no way to know this from 
        // targeting.
        if (!agent.is(PLAYER)) {
            if (Random.nextInt(100) < 10) {
                agentLoc.getBag().remove(this);
            }
        }
    }
    public static Serializer<Bone> SERIALIZER = new TypeOnlySerializer<Bone>() {
        public Bone create(String[] args) {
            return new Bone();
        }
        public String getTag() {
            return "Mundane Items";
        }
    };
}
