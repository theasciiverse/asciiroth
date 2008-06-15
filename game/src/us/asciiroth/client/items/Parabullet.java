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
package us.asciiroth.client.items;

import static us.asciiroth.client.core.Color.DARKVIOLET;
import static us.asciiroth.client.experimental.Attributes.AMMUNITION;
import static us.asciiroth.client.experimental.Attributes.PARALYSIS_RESISTANT;
import static us.asciiroth.client.experimental.Attributes.PARALYZED;
import static us.asciiroth.client.experimental.Attributes.PLAYER;
import us.asciiroth.client.agents.AgentProxy;
import us.asciiroth.client.agents.AgentUtils;
import us.asciiroth.client.agents.Paralyzed;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;

import com.google.gwt.user.client.Random;

/**
 * A bullet that will paralyze an agent when hit, if the agent isn't resistant
 * to paralysis. 
 */
public class Parabullet extends AbstractItem {

    private static final Symbol[] SYMBOLS = new Symbol[] {
        new Symbol("&#8901;", DARKVIOLET),
        new Symbol("&#183;", DARKVIOLET),
        new Symbol("&#8226;", DARKVIOLET)
    };
    
    /** Constructor. */
    Parabullet() {
        super("Paralysis Bullet", AMMUNITION, SYMBOLS[0]);
    }
    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent) {
    	if (agent instanceof AgentProxy) {
    		return;
    	}
        if (agent.is(PLAYER)) {
            Player player = event.getPlayer();
            if (AgentUtils.testResistance(player, PARALYSIS_RESISTANT)) {
                return;
            }
            player.add(PARALYZED);
            // player.getFlags().add(Flags.PARALYZED, true);
        }
        agentLoc.setAgent(new Paralyzed(agent));
    }
    @Override
    public Symbol getSymbol() {
        return SYMBOLS[Random.nextInt(3)];
    }

    /** Type serializer. */
    public static final Serializer<Parabullet> SERIALIZER = new TypeOnlySerializer<Parabullet>() {
        public Parabullet create(String[] args) {
            return new Parabullet();
        }
        public String getTag() {
            return "Ammunition";
        }
    };
}
