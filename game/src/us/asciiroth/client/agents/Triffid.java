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
import us.asciiroth.client.items.PoisonDart;

/**
 * A <a href="http://en.wikipedia.org/wiki/Triffid">Triffid</a>. I love the radio 
 * show that was made out of this story in the '50s. (Actually, I love all radio 
 * drama, it fuels the production of this game. So, homage.)
 * <p>
 * Triffids move relatively slowly but shoot poison darts that prevent the player
 * from being able to heal with Healers. So they're a drag.
 *
 */
public class Triffid extends AbstractAgent implements Agent, Animated {

    private final PoisonDart dart;
    
    /** Constructor. Public access so it can be used in example pieces. */
    public Triffid() {
        super("A Triffid", CombatStats.TRIFFID_CTBH, new Symbol("&#165;", Color.DARKGREEN));
        this.dart = (PoisonDart)Registry.get().getPiece(PoisonDart.class);
    }
    @Override
    public void onHitBy(Event event, Cell agentLoc, Agent agent) {
        event.cancel();
    }
    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent) {
        Game.get().damage(agentLoc, agent, CombatStats.TRIFFID_DAMAGE);
    }
    public void onTick(Cell cell, int tick) {
        if (tick % 10 == 0) {
            // Triffid wants to shoot in the general direction of the player.
            Direction found = AgentUtils.getPathTowardPlayerOrRandom(cell, 36);
            Event event = Game.get().createEvent(found, false);
            Game.get().shootItem(event, cell, dart, this);
        }
        if (tick % 40 == 0) {
            Direction found = AgentUtils.getPathTowardPlayerOrRandom(cell, 400);
            Event event = Game.get().createEvent(found, false);
            Game.get().agentMove(event, cell, this);
        }
    }
    
    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<Triffid>() {
        public Triffid create(String[] args) {
            return new Triffid();
        }
    };

}
