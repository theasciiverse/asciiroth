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
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Effect;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.core.TerrainProxy;
import us.asciiroth.client.effects.InFlightItem;
import us.asciiroth.client.terrain.Wall;
import us.asciiroth.client.util.Util;

/**
 * A stand in terrain replaces an existing terrain for a set amount 
 * of ticks on the animation timeline, then puts the original terrain 
 * back again. It cannot be triggered by a color event because it doesn't
 * know, by itself, how to do a replacement. It is currently only used by 
 * other pieces.
 * <p>
 * Implements TerrainProxy so that it is marked as a compound terrain in
 * the map editor (this seems pointless, you can't use it directly).
 * 
 * @see us.asciiroth.client.terrain.compound.DualTerrain
 *
 */
public class StandIn implements TerrainProxy, Terrain, Animated, Effect {

    private final int ticks;
    private final Terrain active;
    private final Terrain inactive;
    
    public StandIn(Terrain active, Terrain inactive, int ticks) {
        this.active = active;
        this.inactive = inactive;
        this.ticks = ticks;
    }
    public void onTick(Cell cell, int tick) {
        if (tick >= ticks) {
            cell.setTerrain(inactive);
        }
    }
    public boolean isTransient() {
        return false;
    }
    public Terrain getProxiedTerrain() {
        return active;
    }
    public boolean canEnter(Agent agent, Direction direction, Cell from, Cell to) {
        return active.canEnter(agent, direction, from, to);
    }
    public boolean canExit(Agent agent, Direction direction, Cell from, Cell to) {
        return active.canExit(agent, direction, from, to);
    }
    public void onDrop(Event event, Cell cell, Item item) {
        active.onDrop(event, cell, item);
    }
    public void onEnter(Event event, Agent agent, Cell from, Cell to) {
        active.onEnter(event, agent, from, to);
    }
    public void onExit(Event event, Agent agent, Cell from, Cell to) {
        active.onExit(event, agent, from, to);
    }
    public void onFlyOver(Event event, Cell cell, InFlightItem flier) {
        active.onFlyOver(event, cell, flier);
    }
    public void onTrigger(Cell cell) {
        active.onTrigger(cell);
    }
    public String getName() {
        return active.getName();
    }
    public Symbol getSymbol() {
        return active.getSymbol();
    }
    public static final Serializer<StandIn> SERIALIZER = new BaseSerializer<StandIn>() {
        public StandIn create(String[] args) {
            return new StandIn(unescTerrain(args[1]), unescTerrain(args[2]), Integer.parseInt(args[3]));
        }
        public StandIn example() {
            return new StandIn(new Wall(), new ParalysisCell(), 40);
        }
        public String store(StandIn si) {
            return Util.format("StandIn|{0}|{1}|{2}", esc(si.active), 
                esc(si.inactive), Integer.toString(si.ticks));
        }

        public String template(String type) {
            return "StandIn|{terrain}|{terrain}|{number}";
        }
    };
}
