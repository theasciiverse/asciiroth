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
import us.asciiroth.client.Registry;
import us.asciiroth.client.agents.AbstractAnimatedAgent;
import us.asciiroth.client.agents.AgentUtils;
import us.asciiroth.client.board.Board;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.ColorListener;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.State;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.ui.Log;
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
    public void onTick(Context ctx, Cell cell, int tick) {
        if (state.isOff()) {
            friendlyTick(ctx, cell, tick);
        } else {
            hostileTick(ctx, cell, tick);
        }
    }
    protected void hostileTick(Context ctx, Cell cell, int tick) {
    }
    protected void friendlyTick(Context ctx, Cell cell, int tick) {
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
                Cell cell = agentLoc.getAdjacentCell(dir.getReverseDirection());
                if (cell == null) {
                    Log.get().debug("Cell is null");
                }
                talk(event, agentLoc.getAdjacentCell(dir));
            }
        }
    }
    protected void talk(Event event, Cell cell) {
        Board board = event.getBoard();
        Player player = event.getPlayer();
        
        // Assign quest
        if (hasColor(questColor)) {
            board.fireColorEvent(event, questColor);
            turnOffColor(cell, 4);
        } 
        // Quest has been completed
        else if (hasColor(doneColor) && AgentUtils.matchesPlayer(player, flag)) {
            board.fireColorEvent(event, doneColor);
            turnOffColor(cell, 5);
        } 
        // No quest colors, give normal talk message
        else if (Util.isNotBlank(message)) {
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
    private boolean hasColor(Color color) {
        return (color != null && color != Color.NONE);
    }
    private void turnOffColor(Cell cell, int index) {
        Agent agent = cell.getAgent();
        cell.removeAgent(agent);
        
        String key = Registry.get().getKey(agent);
        Log.get().debug("Before: " + key);
        String[] parts = key.split("\\|");
        parts[index] = "None";
        StringBuilder sb = new StringBuilder();
        for (int i=0; i < parts.length; i++) {
            if (i > 0) {
                sb.append("|");
            }
            sb.append(parts[i]);
        }
        Log.get().debug("After: " + sb.toString());
        agent = (Agent)Registry.get().getPiece( sb.toString() );
        cell.setAgent(agent);
    }
}
