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
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;

/**
 * Great old ones are indestructible and do enormous amounts of 
 * damage, but they are not super-fast and have no projectile 
 * weapon. They are best immobilized or trapped, and then avoided.
 *
 */
public class GreatOldOne extends AbstractAgent implements Animated {

    private static final Targeting targeting = new Targeting()
        .setAttackPlayer(true)
        .setDoRandom(true)
        .setDoVisited(true)
        .setRange(12);
    
    /** Constructor. */
    public GreatOldOne() {
        this(Color.NONE);
    }
    
    /**
     * Constructor.
     * @param color
     */
    public GreatOldOne(Color color) {
        super("Great Old One", color, CombatStats.INDESTRUCTIBLE, 
                new Symbol("&xi;", Color.WHITE).setOutside(Color.BLACK)); 
    }

    @Override
    public void onHitBy(Event event, Cell agentLoc, Agent agent) {
        event.cancel();
    }
    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent) {
        Game.get().damage(agentLoc, agent, CombatStats.GOO_DAMAGE);
    }    
    @Override
    public void onDie(Event event, Cell agentLoc) {
        event.getBoard().fireColorEvent(event, color);
    }
    public void onTick(Context ctx, Cell cell, int tick) {
        if (tick % 6 == 0) {
            Game.get().agentMove(cell, this, targeting);
        }
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<GreatOldOne>() {
        public GreatOldOne create(String[] args) {
            return new GreatOldOne((args.length == 2) ? Color.byName(args[1]) : Color.NONE);
        }
        public GreatOldOne example() {
            return new GreatOldOne();
        }
        public String store(GreatOldOne goo) {
            return "GreatOldOne|"+goo.color.getName();
        }
        public String template(String type) {
            return "GreatOldOne|{color?}";
        }
    };
}
