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
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.State;
import us.asciiroth.client.util.Util;

/**
 * A noble. Like a commoner this person runs away when things get hostile, 
 * but a noble holds an item that gets put on the map when the noble is 
 * killed. This piece, if it includes a quest as well, is the most complicated
 * piece in terms of state within the game. 
 *
 */
public class Noble extends NPC {

    private static final Targeting WANDER_TARGETING = 
        new Targeting().moveRandomly();
    private static final Targeting FLEE_TARGETING = 
        new Targeting().fleePlayer(15).moveRandomly();
    
    protected final Item item;

    /**
     * Constructor.
     * @param state
     * @param message
     */
    public Noble(State state, String message, Item item) {
        this(state, message, item, null, null, null, null);
    }
    public Noble(State state, String message) {
        this(state, message, null, null, null, null, null);
    }
    /**
     * Constructor.
     * @param state
     * @param message
     * @param item
     * @param questColor
     * @param doneColor
     * @param flag
     */
    public Noble(State state, String message, Item item, Color questColor, Color doneColor, String inQuestMsg, String flag) {
        this("MallocNoble", state, message, item, questColor, doneColor, inQuestMsg, flag, 
            CombatStats.NOBLE_CTBH, CombatStats.NOBLE_DAMAGE, "&Auml;");
    }
    public Noble(State state, String message, Color questColor, Color doneColor, String inQuestMsg, String flag) {
        this("MallocNoble", state, message, null, questColor, doneColor, inQuestMsg, flag, 
            CombatStats.NOBLE_CTBH, CombatStats.NOBLE_DAMAGE, "&Auml;");
    }
    protected Noble(String name, State state, String message, Item item, Color questColor, 
        Color doneColor, String inQuestMsg, String flag, int chanceToHit, int damage, String symbol) {
        super(name, state, message, questColor, doneColor, inQuestMsg, flag, 
            chanceToHit, damage, symbol);
        this.item = null;
    }
    
    @Override
    protected void friendlyTick(Context ctx, Cell cell, int tick) {
        if (tick % 10 == 0) {
            Game.get().agentMove(cell, this, WANDER_TARGETING);
        }
    }
    @Override
    protected void hostileTick(Context ctx, Cell cell, int tick) {
        if (tick % 4 == 0) {
            Game.get().agentMove(cell, this, FLEE_TARGETING);
        }
    }
    @Override
    public void onDie(Event event, Cell agentLoc) {
        if (item != null) {
            agentLoc.getBag().add(item);    
        }
    }
    /** Type serializer. */
    public static final Serializer<Noble> SERIALIZER = new BaseSerializer<Noble>() {
        public Noble create(String[] args) {
            switch(args.length) {
            case 3:
                return new Noble(State.byName(args[1]), args[2]);
            case 4:
                return new Noble(State.byName(args[1]), args[2], unescItem(args[3]));
            case 7:
                return new Noble(State.byName(args[1]), args[2], Color.byName(args[3]), 
                    Color.byName(args[4]), args[5], args[6]);
            case 8:
                return new Noble(State.byName(args[1]), args[2], unescItem(args[3]), 
                    Color.byName(args[4]), Color.byName(args[5]), args[6], args[7]);
            }
            return null;
        }
        public Noble example() {
            return new Noble(State.OFF, "I am a test");
        }
        public String store(Noble n) {
            // Easily the most complicated serialization because item can be null, the quest flags
            // can be null, or either/or.
            boolean noQuest = (n.questColor == null && n.doneColor == null && n.flag == null);
            if (noQuest) {
                if (n.item == null) {
                    return Util.format("Noble|{0}|{1}", n.state.getName(), n.message);
                } else {
                    return Util.format("Noble|{0}|{1}|{2}", n.state.getName(), n.message, esc(n.item));
                }
            }
            if (n.item == null) {
                return Util.format("Noble|{0}|{1}|{2}|{3}|{4}|{5}", n.state.getName(), 
                    n.message, n.questColor.getName(), n.doneColor.getName(), n.inQuestMsg, n.flag);
            }
            return Util.format("Noble|{0}|{1}|{2}|{3}|{4}|{5}|{6}", n.state.getName(), 
                n.message, esc(n.item), n.questColor.getName(), n.doneColor.getName(), n.inQuestMsg, n.flag);
        }
        public String template(String type) {
            return "Noble|{state}|{message}|{item?} [|{questColor}|{doneColor}|{inQuestMsg}|{flag}]";
        }
        public String getTag() {
            return "People";
        }
        
    };
}
