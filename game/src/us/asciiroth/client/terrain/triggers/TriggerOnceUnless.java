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
package us.asciiroth.client.terrain.triggers;

import us.asciiroth.client.agents.AgentUtils;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.terrain.TerrainUtils;
import us.asciiroth.client.terrain.Wall;
import us.asciiroth.client.util.Util;

/**
 * Trigger that will fire one time, unless the player has a specific flag or a specific item.
 * Otherwise the trigger will show a message, but continue to be active (presumably it makes
 * no sense to disable the trigger after the message as the message indicates a failure and
 * the trigger has yet to fire).  
 */
public class TriggerOnceUnless extends TriggerOnce {

    private final String test;
    
    /**
     * Constructor.
     * @param terrain
     * @param test      the name of a flag or an item that would prevent this 
     *                  trigger from firing. 
     * @param color
     * @param message
     */
    private TriggerOnceUnless(Terrain terrain, String test, Color color, String message) {
        super(terrain, color, message);
        this.test = test;
    }
    private TriggerOnceUnless(Terrain terrain, String test, Color color) {
        this(terrain, test, color, null);
    }
    /**
     * A test value; if this value is present (either as a flag, or as the name of 
     * an item), it will prevent the trigger from firing. 
     * @return      the value that prevents this trigger from firing. 
     */
    public String getTest() {
        return test;
    }
    @Override
    public void onEnterInternal(Event event, Agent agent, Cell from, Cell to, Direction dir) {
        Player player = event.getPlayer();
        if (!AgentUtils.matchesPlayer(player, test)) {
            event.getBoard().fireColorEvent(event, color);
            TerrainUtils.removeDecorator(event, this);
            /*
            if (TerrainUtils.neverVisited(event, this)) {
                event.getBoard().fireColorEvent(event, color);
                TerrainUtils.removeDecorator(event, this);
            }
            */
        } else {
            String message = getMessage();
            if (Util.isNotBlank(message)) {
                Events.get().fireModalMessage(message);
            }
        }
    }
    @Override
    public boolean equals(Object obj) {
        if (obj == this) return true;
        if (!(obj instanceof TriggerOnceUnless)) return false;
        TriggerOnceUnless that = (TriggerOnceUnless)obj;
        return (color == that.color && message == that.message && test == that.test);
    }
    /** Type serializer. */
    public static final Serializer<TriggerOnceUnless> SERIALIZER = new BaseSerializer<TriggerOnceUnless>() {
        public TriggerOnceUnless create(String[] args) {
            if (args.length == 5) {
                return new TriggerOnceUnless(unescTerrain(args[1]), args[2], Color.byName(args[3]), args[4]);    
            } else if (args.length == 4){
                return new TriggerOnceUnless(unescTerrain(args[1]), args[2], Color.byName(args[3]));
            }
            return null;
        }
        public TriggerOnceUnless example() {
            return new TriggerOnceUnless(new Wall(), "test", Color.STEELBLUE, "");
        }
        public String store(TriggerOnceUnless t) {
            if (t.message != null) {
                return Util.format("TriggerOnceUnless|{0}|{1}|{2}|{3}",
                    esc(t.terrain), t.test, t.color.getName(), t.message);
            }
            return Util.format("TriggerOnceUnless|{0}|{1}|{2}",
                esc(t.terrain), t.test, t.color.getName());
        }
        public String template(String type) {
            return "TriggerOnceUnless|{terrain}|{testValue}|{color}|{message?}";
        }
        public String getTag() {
            return "Utility Terrain";
        }
    };
}
