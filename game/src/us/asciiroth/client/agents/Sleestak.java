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

import static us.asciiroth.client.core.Color.LIMEGREEN;
import static us.asciiroth.client.experimental.Attributes.BONE_EATER;
import static us.asciiroth.client.experimental.Attributes.ORGANIC;
import us.asciiroth.client.Registry;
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
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.items.Arrow;

public class Sleestak extends AbstractAnimatedAgent {
    
    private static final Targeting firing = new Targeting()
        .attackPlayer(10);
    
    private static final Targeting moving = new Targeting()
        .dodgeBullets(90)
        .attackPlayer(12)
        .moveRandomly()
        .trackPlayer();

    private final Arrow arrow;

    public Sleestak(Color color) {
        super("Sleestak", (BONE_EATER | ORGANIC), color, CombatStats.SLEESTAK_CTBH, new Symbol("S", LIMEGREEN));
        this.arrow = (Arrow)Registry.get().getPiece(Arrow.class);
    }
    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent, Direction dir) {
        Game.get().damage(agentLoc, agent, CombatStats.SLEESTAK_DAMAGE);
    }
    @Override
    public void onDie(Event event, Cell agentLoc) {
        event.getBoard().fireColorEvent(event, color);
    }
    public void onTick(Context ctx, Cell cell, int tick) {
        if (tick % 12 == 0) {
            Game.get().agentMove(cell, this, moving);
        } else if (tick % 10 == 0) {
            Game.get().shoot(cell, this, arrow, firing);
        }
    }
    
    /** Type serializer. */
    public static final Serializer<Sleestak> SERIALIZER = new BaseSerializer<Sleestak>() {
        public Sleestak create(String[] args) {
            return new Sleestak(Color.byName(args[1]));
        }
        public Sleestak example() {
            return new Sleestak(Color.NONE);
        }
        public String getTag() {
            return "Agents";
        }
        public String store(Sleestak s) {
            return "Sleestak|"+s.color.getName();
        }
        public String template(String type) {
            return "Sleestak|{color}";
        }
    };
}
