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

import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.State;

public class MallocArcher extends Archer {

    /**
     * Constructor.
     * @param state
     * @param message
     */
    public MallocArcher(State state, String message) {
        this(state, message, null, null, null, null);
    }
    /**
     * Constructor.
     * @param state
     * @param message
     * @param questColor
     * @param doneColor
     * @param inQuestMsg
     * @param flag
     */
    public MallocArcher(State state, String message, Color questColor, Color doneColor, String inQuestMsg, String flag) {
        super("Malloc Archer", state, message, questColor, doneColor, inQuestMsg, flag, 
            CombatStats.ARCHER_CTBH, CombatStats.ARCHER_DAMAGE, "&Oacute;");
    }
    /** Type serializer. */
    public static final Serializer<? extends NPC> SERIALIZER = new NPCSerializer<MallocArcher>() {
        public MallocArcher create(String[] args) {
            return (args.length == 7) ?
                new MallocArcher(State.byName(args[1]), args[2], Color.byName(args[3]), Color.byName(args[4]), args[5], args[6]) :
                new MallocArcher(State.byName(args[1]), args[2]);
        }
        public MallocArcher example() {
            return new MallocArcher(State.OFF, "I am a test");
        }
        @Override
        public String getTag() {
            return "Mallocs";
        }
    };
}
