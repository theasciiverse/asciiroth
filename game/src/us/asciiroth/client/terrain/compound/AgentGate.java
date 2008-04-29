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
package us.asciiroth.client.terrain.compound;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.terrain.Decorator;
import us.asciiroth.client.terrain.Wall;

/**
 * An agent gate decorates another terrain type and changes its behavior
 * so that all agents except the player consider that cell impassable, 
 * and will not move through it. This can be used to keep agents in certain
 * areas, if desirable.
 * <p>
 * TODO: If the agent walks right up to the line and the player is standing
 * there, then I think it should attack.
 *
 */
public class AgentGate extends Decorator {

    public AgentGate(Terrain terrain) {
        super(terrain);
    }
    
    @Override
    public boolean canEnter(Agent agent, Direction direction, Cell from, Cell to) {
        // If the to cell has the player in it, the move is an attack, so do it.
        if (!(agent instanceof Player) && !(to.getAgent() instanceof Player)) {
            return false;
        }
        return super.canEnter(agent, direction, from, to);
    }
    @Override
    public boolean canExit(Agent agent, Direction direction, Cell from, Cell to) {
        if (!(agent instanceof Player)) {
            return false;
        }
        return super.canExit(agent, direction, from, to);
    }
    /*
    @Override
    public void onEnterInternal(Event event, Agent agent, Cell from, Cell to) {
        if (!(agent instanceof Player)) {
            event.cancel();
        }
    }
    @Override
    public void onExitInternal(Event event, Agent agent, Cell from, Cell to) {
        if (!(agent instanceof Player)) {
            event.cancel();
        }
    }
    */
    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<AgentGate>() {
        public AgentGate create(String[] args) {
            return new AgentGate(unescTerrain(args[1]));
        }
        public AgentGate example() {
            return new AgentGate(new Wall());
        }
        public String store(AgentGate piece) {
            return "AgentGate|"+esc(piece.terrain);
        }
        public String template(String type) {
            return "AgentGate|{terrain}";
        }
    };
}
