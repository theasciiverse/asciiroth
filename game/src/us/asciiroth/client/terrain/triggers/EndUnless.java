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
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.terrain.Decorator;
import us.asciiroth.client.terrain.Wall;
import us.asciiroth.client.util.Util;

/**
 * A trigger that will end the game unless the player has a specific flag or a specific item. 
 * Unlike the "unless" triggers, there is no ability to show a message on failure here. 
 */
public class EndUnless extends Decorator {

    private final String test;
    private final String url;
    
    /**
     * Constructor.
     * @param terrain
     * @param test      the name of a flag or an item that must be present
     *                  for this trigger to fire.
     * @param url
     */
    private EndUnless(Terrain terrain, String test, String url) {
        super(terrain);
        this.test = test;
        this.url = url;
        if (this.url == null || !this.url.endsWith(".html")) {
            throw new RuntimeException("EndUnless trigger does not specify an URL");
        }
    }
    public Terrain proxy(Terrain terrain) {
        return new EndUnless(terrain, test, url);
    }
    /**
     * A test value; there must be a flag or an item by this name in order for 
     * the trigger to fire.
     * @return      the value needed for this triger to fire.
     */
    public String getTest() {
        return test;
    }
    @Override
    public void onEnterInternal(Event event, Agent agent, Cell from, Cell to, Direction dir) {
        Player player = event.getPlayer();
        if (!AgentUtils.matchesPlayer(player, test)) {
            Game.get().gameOver(this.url);
        }
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<EndUnless>() {
        public EndUnless create(String[] args) {
            return new EndUnless(unescTerrain(args[1]), args[2], args[3]);
        }
        public EndUnless example() {
            return new EndUnless(new Wall(), "value", "test.html");
        }
        public String store(EndUnless t) {
            return Util.format("EndUnless|{0}|{1}|{2}", esc(t.terrain), t.test, t.url);
        }
        public String template(String type) {
            return "EndUnless|{terrain}|{testValue}|{url}";
        }
        public String getTag() {
            return "Utility Terrain";
        }
    };
}
