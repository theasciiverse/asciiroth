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
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.State;
import us.asciiroth.client.items.Bow;
import us.asciiroth.client.util.Util;

/**
 * A noble. Like a commoner this person runs away when things get hostile, 
 * but a noble holds an item that gets put on the map when the noble is 
 * killed.
 *
 */
public class Noble extends NPC {

    private static final Targeting wander = new Targeting().moveRandomly();
    
    private static final Targeting flee = new Targeting()
        .fleePlayer(15)
        .moveRandomly();
    
    private final Item item;

    /**
     * Constructor.
     * @param state
     * @param color
     * @param message
     */
    public Noble(State state, Color color, String message, Item item) {
        this(state, color, message, item, null, null, null);
    }
    /**
     * Constructor.
     * @param state
     * @param color
     * @param message
     * @param item
     * @param questColor
     * @param doneColor
     * @param flag
     */
    public Noble(State state, Color color, String message, Item item, Color questColor, Color doneColor, String flag) {
        super("Noble", state, color, message, questColor, doneColor, flag, CombatStats.NOBLE_CTBH, "&Auml;");
        this.item = item;
    }
    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent, Direction dir) {
        Game.get().damage(agentLoc, agent, CombatStats.NOBLE_DAMAGE);
    }
    @Override
    protected void friendlyTick(Context ctx, Cell cell, int tick) {
        if (tick % 10 == 0) {
            Game.get().agentMove(cell, this, wander);
        }
    }
    @Override
    protected void hostileTick(Context ctx, Cell cell, int tick) {
        if (tick % 4 == 0) {
            Game.get().agentMove(cell, this, flee);
        }
    }
    @Override
    public void onDie(Event event, Cell agentLoc) {
        agentLoc.getBag().add(item);
    }
    /** Type serializer. */
    public static final Serializer<Noble> SERIALIZER = new BaseSerializer<Noble>() {
        public Noble create(String[] args) {
            return (args.length == 5) ?
                new Noble(State.byName(args[1]), Color.byName(args[2]), args[3], unescItem(args[4])) :  
                new Noble(State.byName(args[1]), Color.byName(args[2]), args[3], null);
        }
        public Noble example() {
            return new Noble(State.OFF, Color.STEELBLUE, "I am a test", new Bow());
        }
        public String store(Noble n) {
            return (n.questColor != null && n.doneColor != null && n.flag != null) ?
                Util.format("Noble|{0}|{1}|{2}|{3}|{4}|{5}|{6}",n.state.getName(), n.getColor().getName(), n.message, esc(n.item), n.questColor.getName(), n.doneColor.getName(), n.flag) :
                Util.format("Noble|{0}|{1}|{2}|{3}",n.state.getName(), n.getColor().getName(), n.message, esc(n.item));
        }
        public String template(String type) {
            return "Noble|{state}|{color}|{message}|{item?}|{questColor?}|{doneColor?}|{flag?}";
        }
        public String getTag() {
            return "People";
        }
        
    };
}
