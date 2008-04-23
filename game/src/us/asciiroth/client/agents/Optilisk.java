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

import us.asciiroth.client.Registry;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;
import us.asciiroth.client.items.Parabullet;

/**
 * A beholder or floating eye, a la Nethack. It freezes the player just like the 
 * Nethack variant, but in a manner more in keeping with the arcade-like nature of
 * Asciiroth. These guys can be deadly. 
 *
 */
public class Optilisk extends AbstractAgent implements Agent, Animated {

    private final Parabullet bullet;
    
    /** Constructor. Public access so it can be used in example pieces. */
    public Optilisk() {
        super("Optilisk", CombatStats.OPTILISK_CTBH, new Symbol("e", Color.BLUE).setOutside(Color.DARKBLUE));
        this.bullet = (Parabullet)Registry.get().getPiece(Parabullet.class);
    }
    @Override
    public void onHitBy(Event event, Cell agentLoc, Agent agent) {
        event.cancel();
    }
    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent) {
        Game.get().damage(agentLoc, agent, CombatStats.OPTILISK_DAMAGE);
    }
    public void onTick(Cell cell, int tick) {
        if (tick % 10 == 0) {
            Direction found = AgentUtils.getPathTowardPlayer(cell, 10);
            if (found != null) { // TODO: Triffids...
                Event event = Game.get().createEvent(found, false);
                Game.get().shootItem(event, cell, bullet, this);
            }
        } else if (tick % 5 == 0) {
            Direction found = AgentUtils.getPathTowardPlayerOrRandom(cell, 14);
            Event event = Game.get().createEvent(found, false);
            Game.get().agentMove(event, cell, this);
        }
    }
    
    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<Optilisk>() {
        public Optilisk create(String[] args) {
            return new Optilisk();
        }
    };

}
