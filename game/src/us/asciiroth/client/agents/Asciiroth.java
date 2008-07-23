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

import static us.asciiroth.client.core.Color.CYAN;
import static us.asciiroth.client.core.Color.DARKSEAGREEN;
import static us.asciiroth.client.core.Color.GREENYELLOW;
import static us.asciiroth.client.core.Color.NONE;
import static us.asciiroth.client.core.Flags.FIRE_RESISTANT;
import static us.asciiroth.client.core.Flags.PARALYSIS_RESISTANT;
import static us.asciiroth.client.core.Flags.STONING_RESISTANT;
import us.asciiroth.client.Registry;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.ColorListener;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.items.Agentray;
import us.asciiroth.client.items.Weakray;
import us.asciiroth.client.util.Util;

/**
 * Supposed to be a boss agent, but really it's boring... just more of
 * the same, and with Terminus Est, quite easily defeated. Needs work.
 */
public class Asciiroth extends AbstractAnimatedAgent implements ColorListener {

    private static final Targeting FIRING_TARGETING = 
        new Targeting().attackPlayer(20);
    private static final Targeting TARGETING = 
        new Targeting().attackPlayer(25).dodgeBullets(100)
        .keepDistance(4).trackPlayer().moveRandomly();
    
    private static final Symbol[] SYMBOLS = {
        new Symbol("&alefsym;", CYAN),
        new Symbol("&alefsym;", DARKSEAGREEN),
        new Symbol("&alefsym;", GREENYELLOW)
    };
    
    private final Weakray weakray;
    private final Agentray agentray;
    private final Agent agent;
    
    public Asciiroth(Color color, Agent agent) {
        super("Asciiroth", (PARALYSIS_RESISTANT | STONING_RESISTANT | FIRE_RESISTANT), 
            color, CombatStats.ASCIIROTH_CTBH, SYMBOLS[0]);
        this.weakray = (Weakray)Registry.get().getPiece(Weakray.class);
        this.agent = agent;
        this.agentray = new Agentray(agent);
    }
    public void onTick(Context ctx, Cell cell, int tick) {
        if (tick % 3 == 0) {
            Game.get().agentMove(cell, this, TARGETING);            
        } else if (tick % 11 == 0){
            Game.get().shoot(cell, this, weakray, FIRING_TARGETING);
        } else {
            Events.get().fireRerender(cell, this, SYMBOLS[tick%3]);
        }
    }
    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent, Direction dir) {
        Game.get().damage(agentLoc, agent, CombatStats.ASCIIROTH_DAMAGE);
    }
    public void onColorEvent(Context ctx, Cell cell) {
        Game.get().shoot(cell, this, agentray, FIRING_TARGETING);
    }
    public static final Serializer<Asciiroth> SERIALIZER = new BaseSerializer<Asciiroth>() {
        public Asciiroth create(String[] args) {
            return new Asciiroth(Color.byName(args[1]), unescAgent(args[2]));
        }
        public Asciiroth example() {
            return new Asciiroth(Color.NONE, new LightningLizard(NONE));
        }
        public String getTag() {
            return "Agents";
        }
        public String store(Asciiroth a) {
            return Util.format("Asciiroth|{0}|{1}",a.color.getName(),esc(a.agent));
        }
        public String template(String type) {
            return "Asciiroth|{color}|{agent}";
        }
    };
}
