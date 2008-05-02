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
package us.asciiroth.client.agents;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;

/**
 * Our first movin', fightin' agent.
 *
 */
public class Squeaky extends AbstractAgent implements Animated {
    
    private static final Targeting targeting = new Targeting()
        .setAttackPlayer(true)
        .setDoRandom(true)
        .setDoVisited(true)
        .setRange(6);
    
    /** Constructor. */
    private Squeaky() {
        super("Squeaky", CombatStats.SQUEAKY_CTBH, new Symbol("&amp;", Color.WHITE)
            .setOutside(Color.BLACK));
    }
    @Override
    public void onHitBy(Event event, Cell agentLoc, Agent agent) {
        event.cancel();
    }
    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent) {
        Game.get().damage(agentLoc, agent, CombatStats.SQUEAKY_DAMAGE);
    }    
    public void onTick(Cell cell, int tick) {
        if (tick % 5 == 0) {
            Game.get().agentMove(cell, this, targeting);
        }
    }
    
    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<Squeaky>() {
        public Squeaky create(String[] args) {
            return new Squeaky();
        }
    };
}
