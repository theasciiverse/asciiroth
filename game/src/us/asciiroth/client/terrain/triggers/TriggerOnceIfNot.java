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

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.terrain.Wall;
import us.asciiroth.client.util.Util;

/**
 * Trigger that will fire one time, unless the player has a specific flag or a specific item.
 * The Unless* triggers differ in an important respect from the other triggers: <em>the 
 * message if it is provided will display if the trigger fails to fire, not if it does 
 * fire.</em> You can thus structure your conditions to show messages either when the 
 * trigger does or does not fire. 
 */
public class TriggerOnceIfNot extends TriggerOnce {

    private final String test;
    
    /**
     * Constructor.
     * @param terrain
     * @param test      the name of a flag or an item that would prevent this 
     *                  trigger from firing. 
     * @param color
     * @param message
     */
    public TriggerOnceIfNot(Terrain terrain, String test, Color color, String message) {
        super(terrain, color, message);
        this.test = test;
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
    public void onEnterInternal(Event event, Agent agent, Cell from, Cell to) {
        Player player = event.getPlayer();
        if (player.getFlags().not(test) && player.getBag().getByName(test) == null) {
            // Now only fire if the key for this trigger instance hasn't already
            // been added as an invisible flag.
            if (hasNotHappened(event)) {
                event.getBoard().trigger(getColor());
                String message = getMessage();
                if (message != null && message.length() > 0) {
                    if (message.endsWith(".html")) {
                        Game.get().displayDialog(message);
                    } else {
                        event.addMessage(to, message);
                    }
                }
            }
        }
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<TriggerOnceIfNot>() {
        public TriggerOnceIfNot create(String[] args) {
            return new TriggerOnceIfNot(unescTerrain(args[1]), args[2], Color.byName(args[3]), args[4]);
        }
        public TriggerOnceIfNot example() {
            return new TriggerOnceIfNot(new Wall(), "test", Color.STEELBLUE, "");
        }
        public String store(TriggerOnceIfNot t) {
            return Util.format("TriggerOnceIfNot|{0}|{1}|{2}|{3}",
                esc(t.getProxiedTerrain()), t.getTest(), t.getColor().getName(), t.getMessage()
            );
        }
        public String template(String type) {
            return "TriggerOnceIfNot|{terrain}|{testValue}|{color}|{message}";
        }
    };
}
