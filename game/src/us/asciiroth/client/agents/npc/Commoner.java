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

import us.asciiroth.client.agents.Targeting;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.State;
import us.asciiroth.client.util.Util;

/**
 * Commoner. 
 *
 */
public class Commoner extends TalkingNPC {

    private static final Targeting wander = new Targeting().moveRandomly();
    
    private static final Targeting flee = new Targeting()
        .fleePlayer(10)
        .moveRandomly();
    
    /**
     * Constructor.
     * @param state
     * @param color
     * @param flag
     * @param success
     */
    public Commoner(State state, Color color, String flag, Color success) {
        super("Commoner", color, CombatStats.COMMONER_CTBH, "A", state, flag, success);
    }
    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent, Direction dir) {
        Game.get().damage(agentLoc, agent, CombatStats.COMMONER_DAMAGE);
    }
    public void onTick(Context ctx, Cell cell, int tick) {
        if (state.isOff()) {
            if (tick % 10 == 0) {
                Game.get().agentMove(cell, this, wander);
            }
        } else {
            if (tick % 4 == 0) {
                Game.get().agentMove(cell, this, flee);
            }
        }
    }
    
    /** Type serializer. */
    public static final Serializer<Commoner> SERIALIZER = new BaseSerializer<Commoner>() {
        public Commoner create(String[] args) {
            return new Commoner(State.byName(args[1]), Color.byName(args[2]), args[3], Color.byName(args[4]));
        }
        public Commoner example() {
            return new Commoner(State.OFF, Color.STEELBLUE, "test", Color.STEELBLUE);
        }
        public String store(Commoner c) {
            return Util.format("Commoner|{0}|{1}|{2}|{3}", 
                c.state.getName(), c.color.getName(), c.flag, c.success.getName());
        }
        public String template(String type) {
            return "Commoner|{state}|{color}|{flag}|{successColor}";
        }
        public String getTag() {
            return "People";
        }
    };
}
