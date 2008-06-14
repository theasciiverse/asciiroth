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

import static us.asciiroth.client.experimental.Attributes.MELEE_WEAPON;
import static us.asciiroth.client.experimental.Attributes.PLAYER;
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
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.State;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.items.Bullet;
import us.asciiroth.client.util.Util;

public class Rifleman extends NPC {
    
    private static final Targeting wander = new Targeting().moveRandomly();
    
    private static final Targeting attack = new Targeting()
        .moveRandomly()
        .attackPlayer(10)
        .trackPlayer()
        .keepDistance(4);

    private static final Targeting fire = new Targeting().attackPlayer(10);
    
    private final Bullet bullet;
    
    public Rifleman(State state, Color color) {
        super("Rifleman", color, CombatStats.RIFLEMAN_CTBH, "&Aring;", state);
        this.bullet = (Bullet)Registry.get().getPiece(Bullet.class);
    }
    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent, Direction dir) {
        Game.get().damage(agentLoc, agent, CombatStats.RIFLEMAN_DAMAGE);
    }
    @Override
    public void onHitBy(Event event, Cell agentLoc, Agent agent, Direction dir) {
        super.onHitBy(event, agentLoc, agent, dir);
        // Assuming NPC is not hostile... which means player isn't wielding
        // a weapon at this NPC. The problem is that this code executes
        // even if you just removed this archer...
        if (state.isOff() && agent.is(PLAYER)) {
            // The problem 
            Item item = event.getPlayer().getBag().getSelected();
            if (item.not(MELEE_WEAPON)) {
                Events.get().fireModalMessage("Not now, I'm on patrol!");    
            }
        }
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
                Game.get().shoot(cell, this, bullet, fire);
            }
        }
    }
    /** Type serializer. */
    public static final Serializer<Rifleman> SERIALIZER = new BaseSerializer<Rifleman>() {
        public Rifleman create(String[] args) {
            return new Rifleman(State.byName(args[1]), Color.byName(args[2]));
        }
        public Rifleman example() {
            return new Rifleman(State.OFF, Color.STEELBLUE);
        }
        public String store(Rifleman r) {
            return Util.format("Rifleman|{0}|{1}", r.state.getName(), r.color.getName());
        }
        public String template(String type) {
            return "Rifleman|{state}|{color}";
        }
        public String getTag() {
            return "People";
        }
    };
}
