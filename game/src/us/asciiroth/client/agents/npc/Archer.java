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
package us.asciiroth.client.agents.npc;

import us.asciiroth.client.Registry;
import us.asciiroth.client.agents.Targeting;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.State;
import us.asciiroth.client.items.Arrow;

public class Archer extends NPC {
    
    private static final Targeting wander = new Targeting().moveRandomly();
    
    private static final Targeting attack = new Targeting()
        .moveRandomly()
        .attackPlayer(10)
        .trackPlayer()
        .keepDistance(4);

    private static final Targeting fire = new Targeting().attackPlayer(10);
    
    private final Arrow arrow;
    
    public Archer(State state, Color color, String message) {
        super("Archer", state, color, message, CombatStats.ARCHER_CTBH, "&Aacute;");
        this.arrow = (Arrow)Registry.get().getPiece(Arrow.class);
    }
    public Archer(State state, Color color, String message, Color questColor, Color doneColor, String flag) {
        super("Archer", state, color, message, questColor, doneColor, flag, CombatStats.ARCHER_CTBH, "&Aacute;");
        this.arrow = (Arrow)Registry.get().getPiece(Arrow.class);
    }
    
    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent, Direction dir) {
        Game.get().damage(agentLoc, agent, CombatStats.ARCHER_DAMAGE);
    }
    public void onTick(Context ctx, Cell cell, int tick) {
        if (state.isOff()) {
            if (tick % 10 == 0) {
                Game.get().agentMove(cell, this, wander);
            }
        } else {
            if (tick % 4 == 0) {
                Game.get().agentMove(cell, this, attack);
            }
            if (tick % 5 == 0) {
                Game.get().shoot(cell, this, arrow, fire);
            }
        }
    }
    
    public static final Serializer<? extends NPC> SERIALIZER = new NPCSerializer<Archer>() {
        public Archer create(String[] args) {
            return (args.length == 7) ?
                new Archer(State.byName(args[1]), Color.byName(args[2]), args[3], Color.byName(args[4]), Color.byName(args[5]), args[6]) :
                new Archer(State.byName(args[1]), Color.byName(args[2]), args[3]);
        }
        public Archer example() {
            return new Archer(State.OFF, Color.STEELBLUE, "");
        }
    };
}
