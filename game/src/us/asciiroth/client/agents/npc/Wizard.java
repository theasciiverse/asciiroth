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
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.State;
import us.asciiroth.client.items.Fireball;
import us.asciiroth.client.items.Parabullet;
import us.asciiroth.client.util.Util;

import com.google.gwt.user.client.Random;

/**
 *  Wizards are talking NPCs who are also good in combat, firing paralyzing bullets as
 *  well as fireballs.
 *
 */
public class Wizard extends TalkingNPC {
    
    private static final Targeting wander = new Targeting().moveRandomly();
    
    private static final Targeting attack = new Targeting()
        .moveRandomly()
        .attackPlayer(10)
        .trackPlayer()
        .keepDistance(4);

    private static final Targeting fire = new Targeting().attackPlayer(10);
    
    private final Fireball fireball;
    private final Parabullet parabullet;
    
    public Wizard(State state, Color color, String flag, Color success) {
        super("Wizard", color, CombatStats.WIZARD_CTBH, "&Atilde;", state, flag, success);
        this.fireball = (Fireball)Registry.get().getPiece(Fireball.class);
        this.parabullet = (Parabullet)Registry.get().getPiece(Parabullet.class);
        
    }
    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent, Direction dir) {
        Game.get().damage(agentLoc, agent, CombatStats.WIZARD_DAMAGE);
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
                if (Random.nextInt(3) == 0) {
                    Game.get().shoot(cell, this, parabullet, fire);
                } else {
                    Game.get().shoot(cell, this, fireball, fire);    
                }
            }
        }
    }
    
    public static final Serializer<Wizard> SERIALIZER = new BaseSerializer<Wizard>() {
        public Wizard create(String[] args) {
            return new Wizard(State.byName(args[1]), Color.byName(args[2]), args[3], Color.byName(args[4]));
        }
        public Wizard example() {
            return new Wizard(State.OFF, Color.STEELBLUE, "test", Color.STEELBLUE);
        }
        public String store(Wizard w) {
            return Util.format("Wizard|{0}|{1}|{2}|{3}", 
                w.state.getName(), w.color.getName(), w.flag, w.success.getName());
        }
        public String template(String type) {
            return "Wizard|{state}|{color}|{flag}|{successColor}";
        }
        public String getTag() {
            return "People";
        }
    };
}
