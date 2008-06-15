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
import static us.asciiroth.client.experimental.Attributes.AMMUNITION;
import static us.asciiroth.client.experimental.Attributes.MELEE_WEAPON;
import us.asciiroth.client.agents.AbstractAnimatedAgent;
import us.asciiroth.client.agents.AgentUtils;
import us.asciiroth.client.board.Board;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.board.CellVisitor;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.State;
import us.asciiroth.client.core.Symbol;

/**
 * Support for very simple NPC-like behavior. These pieces are currenty experimental.
 * <p>
 * All NPCs have state and are in a friendly posture when off, a hostile posture when on. 
 * All are linked by their color so that if one dies or is attacked, all become hostile 
 * to the player. (This is like a color event but NPCs are not terrain, so it's really 
 * not the same thing.) This is their unique combat-based capability relative to other 
 * agents, and some NPCs are just about combat. If talked to, they just say something 
 * generic.
 * <p>
 * In addition, some RPCs will "talk" when touched by the player without using a weapon. 
 * In that case they will either fire a failure color event (the same color used to 
 * link them together for hostility, but this is a true, terrain-based color event... 
 * confusing I know) or a success color event (so they have two colors associated with 
 * them in total that do three things). Whether they fire one or the other depends on 
 * whether the player has a specific flag as indicated by the agent instance. 
 * <p>
 * In game terms, NPCs combine "trigger if" and "trigger unless" behavior. However, 
 * unlike triggers they do nothing per se. Using the color events, you must implement 
 * their behavior with utility terrains on the board like <code>Messenger</code> and 
 * <code>Flagger</code>. 
 * <p>
 * Although NPC-type characters are pretty simplistic, they still push the boundaries 
 * of what Asciirtoh was originally designed to do (it was supposed to be an exploratory
 * puzzle game). But it should be possible to build a simple overworld and provide 
 * simple quests with these folks. 
 *
 */
public abstract class NPC extends AbstractAnimatedAgent {
    
    protected final State state;
    
    public NPC(String name, Color color, int ctbh, String symbol, State state) {
        super(name, 0L, color, ctbh,
            state.isOn() ?
            new Symbol(symbol, PALEVIOLETRED, null, PALEVIOLETRED, null) :
            new Symbol(symbol, WHITE, null, BLACK, null)
        );
        this.state = state;
    }
    public State getState() {
        return state;
    }
    /**
     * When an NPC is hit, other NPCs of the same color on the board become 
     * "hostile", and start attacking the player. The current NPC is put into
     * attack mode the same way.
     */
    @Override
    public void onHitBy(Event event, Cell agentLoc, Agent agent, Direction dir) {
        event.cancel();
        if (state.isOn() || !agentLoc.containsPlayer()) {
            return; // We're already all hostile.
        }
        // If state were on then presumably they are all already hostile
        Item item = event.getPlayer().getBag().getSelected();
        if (item.is(MELEE_WEAPON)) {
            alliesBecomeHostile(event.getBoard());    
        }
    }
    @Override
    public void onHitBy(Event event, Cell itemLoc, Item item, Direction dir) {
        if (state.isOn()) {
            return;
        }
        // This fixes an odd bug where if you swap out the agent while it's being 
        // hit, the new piece is frozen and invisible on the cell. When the
        // NPCs are first going to hostile, just cancel the attack.
        event.cancel();
        if (item.is(MELEE_WEAPON) || item.is(AMMUNITION)) {
            // TODO: Here again and absurdly, we don't know where this agent is...
            alliesBecomeHostile(event.getBoard());
        }
    }
    @Override
    public void onDie(Event event, Cell cell) {
    }
    protected void alliesBecomeHostile(Board board) {
        board.visit(new CellVisitor() {
            public boolean visit(Cell cell, int range) {
                Agent agent = cell.getAgent();
                if (agent != null && agent instanceof NPC && agent.getColor() == color) {
                    cell.removeAgent(agent);
                    cell.setAgent(AgentUtils.getAgentOtherState(agent, State.OFF));
                }
                return true;
            }
        });
    }
    
    
}
