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

import static us.asciiroth.client.core.Color.BLACK;
import static us.asciiroth.client.core.Color.PALEVIOLETRED;
import static us.asciiroth.client.core.Color.WHITE;
import static us.asciiroth.client.core.Flags.AMMUNITION;
import static us.asciiroth.client.core.Flags.MELEE_WEAPON;
import us.asciiroth.client.agents.AbstractAnimatedAgent;
import us.asciiroth.client.agents.AgentUtils;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.ColorListener;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.State;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.util.Util;

public abstract class NPC extends AbstractAnimatedAgent implements ColorListener {
    
    protected final State state;
    protected final String message;
    protected final Color questColor;
    protected final Color doneColor;
    protected final String flag; 

    /**
     * Full, insane base constructor. 
     * @param name
     * @param state
     * @param alertColor
     * @param message
     * @param questColor
     * @param doneColor
     * @param flag
     * @param chanceToHit
     * @param symbol
     */
    protected NPC(String name, State state, Color alertColor, String message, 
        Color questColor, Color doneColor, String flag, int chanceToHit, String symbol) {
        super(name, 0, alertColor, chanceToHit,
            state.isOn() ?
                new Symbol(symbol, PALEVIOLETRED, null, PALEVIOLETRED, null) :
                new Symbol(symbol, WHITE, null, BLACK, null)
        );
        if (state == null) {
            throw new RuntimeException("NPC must have state");
        }
        if (message == null) {
            throw new RuntimeException("NPC must have talk message");
        }
        this.state = state;
        this.message = message;
        // These are optional.
        this.questColor = questColor;
        this.doneColor = doneColor;
        this.flag = flag;
    }
    /**
     * Constructor for NPCs that talk but do not provide quests.
     * @param name
     * @param state
     * @param alertColor
     * @param message
     * @param chanceToHit
     * @param symbol
     */
    protected NPC(String name, State state, Color alertColor, String message, 
        int chanceToHit, String symbol) {
        this(name, state, alertColor, message, null, null, null, chanceToHit, symbol);
    }
    @Override
    public void onDie(Event event, Cell cell) {
        // Do nothing
    }
    @Override
    public void onHitBy(Event event, Cell agentLoc, Agent agent, Direction dir) {
        super.onHitBy(event, agentLoc, agent, dir);
        if (state.isOff()) {
            Item item = event.getPlayer().getBag().getSelected();
            if (item.is(MELEE_WEAPON)) {
                event.getBoard().fireColorEvent(event, color);
            } else {
                talk();
            }
        }
    }
    protected void talk() {
        if (Util.isNotBlank(message)) {
            Events.get().fireModalMessage(message);    
        }
    }
    @Override
    public void onHitBy(Event event, Cell itemLoc, Item item, Direction dir) {
        super.onHitBy(event, itemLoc, item, dir);
        if (state.isOff()) {
            if (item.is(MELEE_WEAPON) || item.is(AMMUNITION)) {
                event.getBoard().fireColorEvent(event, color);
            }
        }
    }
    public void onColorEvent(Context ctx, Cell cell) {
        // We know there's an agent on this cell of the appropriate color
        Agent agent = cell.getAgent();
        if (agent instanceof NPC && ((NPC)agent).state.isOff()) {
            cell.removeAgent(agent);
            cell.setAgent( AgentUtils.getAgentOtherState(agent, state) );
        }
    }
}
