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

import static us.asciiroth.client.experimental.Attributes.PLAYER;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.State;

/**
 * An NPC that fires an event when touched peacefully by the player. The event fired
 * depends on whether or not the player possesses a given flag. 
 * 
 * TODO: The NPC classes are experimental and going into greater complication than
 * I intended for this game. The goal is to have some unique combat behavior (a 
 * group of agents that are peaceful but can all go hostile together), some of whom
 * can impart information or perform other work by firing a color event. 
 */
public abstract class TalkingNPC extends NPC implements Animated {

    protected final String flag;
    protected final Color success;
    
    public TalkingNPC(String name, Color color, int ctbh, String symbol, State state, 
        String flag, Color success) {
        super(name, color, ctbh, symbol, state);
        this.flag = flag;
        this.success = success;
    }
    /**
     * When touched by the player, if the touch is not hostile (not involving 
     * a weapon), then we check to see if the player has the indicated flag and
     * fire either a failure color event or a success color event.
     */
    @Override
    public void onHitBy(Event event, Cell agentLoc, Agent agent, Direction dir) {
        // Handles attack, and conversion to hostility
        super.onHitBy(event, agentLoc, agent, dir);
        // Assuming NPC is not hostile... which means player isn't wielding
        // a weapon at this NPC
        
        // TODO: This doesn't work, because the agent is replaced and then 
        // the rest of the method executes, and this peaceful NPC, now off the
        // board, fires a color event. There's many things about NPCs that 
        
        if (state.isOff() && agent.is(PLAYER)) {
            if (event.getPlayer().getFlags().is(flag)){
                event.getBoard().fireColorEvent(event, success);
            } else {
                event.getBoard().fireColorEvent(event, color);
            }
        }
    }
}
