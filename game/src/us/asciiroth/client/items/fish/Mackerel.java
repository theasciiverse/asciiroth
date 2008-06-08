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

import static us.asciiroth.client.core.Color.DARKKHAKI;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;

/**
 * Mackerels... everyone knows a mackerel makes a great weapon when wielded, 
 * as good as a sword.
 *
 */
public class Mackerel extends Fish {

    /** Constructor. */
    private Mackerel() {
        super("Mackerel", new Symbol("&prop;", DARKKHAKI));
    }
    @Override
    public void onUse(Event event) {
        super.onUse(event);
    }
    @Override
    public void onHit(Event event, Cell cell, Agent agent) {
        Game.get().damage(cell, agent, CombatStats.SWORD_DAMAGE);
    }
    /** Type serializer. */
    public static final Serializer<Mackerel> SERIALIZER = new TypeOnlySerializer<Mackerel>() {
        public Mackerel create(String[] args) {
            return new Mackerel();
        }
        public String getTag() {
            return "Fish";
        }
    };
}
