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

import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.CombatStats;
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
public class MallocNoble extends Noble {

    /**
     * Constructor.
     * @param state
     * @param message
     */
    public MallocNoble(State state, String message, Item item) {
        this(state, message, item, null, null, null, null);
    }
    public MallocNoble(State state, String message) {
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
    public MallocNoble(State state, String message, Item item, Color questColor, 
        Color doneColor, String inQuestMsg, String flag) {
        super("Malloc Lord", state, message, item, questColor, doneColor, inQuestMsg, flag, 
            CombatStats.NOBLE_CTBH, CombatStats.NOBLE_DAMAGE, "&Ouml;");
    }
    public MallocNoble(State state, String message, Color questColor, Color doneColor, 
        String inQuestMsg, String flag) {
        super("Malloc Lord", state, message, null, questColor, doneColor, inQuestMsg, flag, 
            CombatStats.NOBLE_CTBH, CombatStats.NOBLE_DAMAGE, "&Auml;");
    }
    /** Type serializer. */
    public static final Serializer<MallocNoble> SERIALIZER = new BaseSerializer<MallocNoble>() {
        public MallocNoble create(String[] args) {
            switch(args.length) {
            case 3:
                return new MallocNoble(State.byName(args[1]), args[2]);
            case 4:
                return new MallocNoble(State.byName(args[1]), args[2], unescItem(args[3]));
            case 7:
                return new MallocNoble(State.byName(args[1]), args[2], Color.byName(args[3]), 
                    Color.byName(args[4]), args[5], args[6]);
            case 8:
                return new MallocNoble(State.byName(args[1]), args[2], unescItem(args[3]), 
                    Color.byName(args[4]), Color.byName(args[5]), args[6], args[7]);
            }
            return null;
        }
        public MallocNoble example() {
            return new MallocNoble(State.OFF, "I am a test");
        }
        public String store(MallocNoble n) {
            // Easily the most complicated serialization because item can be null, the quest flags
            // can be null, or either/or.
            boolean noQuest = (n.questColor == null && n.doneColor == null && n.flag == null);
            if (noQuest) {
                if (n.item == null) {
                    return Util.format("MallocNoble|{0}|{1}", n.state.getName(), n.message);
                } else {
                    return Util.format("MallocNoble|{0}|{1}|{2}", n.state.getName(), n.message, esc(n.item));
                }
            }
            if (n.item == null) {
                return Util.format("MallocNoble|{0}|{1}|{2}|{3}|{4}|{5}", n.state.getName(), 
                    n.message, n.questColor.getName(), n.doneColor.getName(), n.inQuestMsg, n.flag);
            }
            return Util.format("MallocNoble|{0}|{1}|{2}|{3}|{4}|{5}|{6}", n.state.getName(), 
                n.message, esc(n.item), n.questColor.getName(), n.doneColor.getName(), n.inQuestMsg, n.flag);
        }
        public String template(String type) {
            return "MallocNoble|{state}|{message}|{item?} [|{questColor}|{doneColor}|{inQuestMsg}|{flag}]";
        }
        public String getTag() {
            return "Mallocs";
        }
        
    };
}
