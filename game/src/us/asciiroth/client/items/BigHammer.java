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

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;

/**
 * Big hammer, really more like a warhammer, a useful weapon but also able to 
 * break open crates.  
 * <p>
 * TODO: Delete.
 *
 */
public class BigHammer extends AbstractItem implements Weapon {

    private BigHammer() {
        super("Big Hammer", new Symbol("T", Color.WHITE).setOutside(Color.BLACK));
    }

    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent) {
        Game.get().damage(agentLoc, agent, CombatStats.BIG_HAMMER_DAMAGE);
    }

    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<BigHammer>() {
        public BigHammer create(String[] args) {
            return new BigHammer();
        }
        public String getTag() {
            return "Weapon";
        }
    };
}
