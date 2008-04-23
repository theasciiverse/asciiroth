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

import com.google.gwt.user.client.Random;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Flags;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;

/**
 * If this dart hits the player, the player is poisoned, and cannot heal
 * until the poisoning is removed. 
 */
public class PoisonDart extends AbstractItem implements Ammunition {

    /** Constructor. */
    private PoisonDart() {
        super("Poison Dart", new Symbol("&#39;", Color.SADDLEBROWN));
    }
    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent) {
        Game.get().damage(agentLoc, agent, CombatStats.DART_DAMAGE);
        Player player = event.getPlayer();
        if (agent == player) {
            if (player.getFlags().is(Flags.POISON_RESISTANT)) {
                if (Random.nextInt(100) < 20) {
                    event.getPlayer().getFlags().remove(Flags.POISON_RESISTANT);
                }
            } else {
                player.getFlags().add(Flags.POISONED, true);    
            }
        }
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<PoisonDart>() {
        public PoisonDart create(String[] args) {
            return new PoisonDart();
        }
    };
}
