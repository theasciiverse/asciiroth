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
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.event.Events;

/**
 * Our first movin', fightin' agent. Does not have a ranged weapon or a 
 * great range, but does a good amount of damage. Fires a color event when 
 * killed.
 *
 */
public class Rhindle extends AbstractAgent implements Animated {
    
    private static final Targeting targeting = new Targeting()
        .dodgeBullets(90)
        .attackPlayer(10)
        .moveRandomly()
        .trackPlayer()
        .likesBones();
    
    /**
     * Constructor.
     * @param color
     */
    public Rhindle(Color color) {
        super("Rhindle", color, CombatStats.SQUEAKY_CTBH, 
            new Symbol("&amp;", Color.WHITE).setOutside(Color.BLACK));
    }
    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent, Direction dir) {
        Game.get().damage(agentLoc, agent, CombatStats.SQUEAKY_DAMAGE);
    }
    @Override
    public void onDie(Event event, Cell agentLoc) {
        Events.get().fireMessage(agentLoc, "I'm dead...");
        event.getBoard().fireColorEvent(event, color);
    }
    public void onTick(Context ctx, Cell cell, int tick) {
        if (tick % 5 == 0) {
            Game.get().agentMove(cell, this, targeting);
        }
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<Rhindle>() {
        public Rhindle create(String[] args) {
            return new Rhindle(Color.byName(args[1]));
        }
        public Rhindle example() {
            return new Rhindle(Color.NONE);
        }
        public String store(Rhindle s) {
            return "Rhindle|"+s.color.getName();
        }
        public String template(String type) {
            return "Rhindle|{color}";
        }
        public String getTag() {
            return "Agents";
        }
    };
}
