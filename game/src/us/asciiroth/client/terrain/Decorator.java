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
package us.asciiroth.client.terrain;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.AbstractPiece;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.core.TerrainProxy;
import us.asciiroth.client.effects.InFlightItem;

/**
 * A base class for terrain types that can augment the behavior of another terrain, 
 * looking like that terrain but behaving differently.
 * <p>
 * TODO: A big problem with this is that the decorator never changes the appearance
 * of the underlying terrain...
 *  
 */
public abstract class Decorator extends AbstractPiece implements Terrain, TerrainProxy {
    
    /** The terrain that is decorated. */
    protected final Terrain terrain;
    
    /**
     * Constructor.
     * @param terrain
     */
    public Decorator(Terrain terrain) {
        super(terrain.getName(), terrain.getSymbol());
        if (terrain == null) {
            throw new RuntimeException("Decorator must be created with a terrain");
        }
        this.terrain = terrain;
    }
    /**
     * Constructor.
     * @param terrain
     * @param symbol
     */
    public Decorator(Terrain terrain, Symbol symbol) {
        super(terrain.getName(), symbol);
        if (terrain == null) {
            throw new RuntimeException("Decorator must be created with a terrain");
        }
        this.terrain = terrain;
    }
    public Terrain getProxiedTerrain() {
        return terrain;
    }
    public boolean canEnter(Agent agent, Direction direction, Cell from, Cell to) {
        return terrain.canEnter(agent, direction, from, to);
    }
    public boolean canExit(Agent agent, Direction direction, Cell from, Cell to) {
        return terrain.canExit(agent, direction, from, to);
    }
    public void onEnter(Event event, Agent agent, Cell from, Cell to) {
        terrain.onEnter(event, agent, from, to);
        onEnterInternal(event, agent, from, to);    
    }
    public void onExit(Event event, Agent agent, Cell from, Cell to) {
        terrain.onExit(event, agent, from, to);
        onExitInternal(event, agent, from, to);
    }
    public void onFlyOver(Event event, Cell cell, InFlightItem flier) {
        terrain.onFlyOver(event, cell, flier);
        onFlyOverInternal(event, cell, flier);
    }
    public void onDrop(Event event, Cell cell, Item item) {
        terrain.onDrop(event, cell, item);
        onDropInternal(event, cell, item);
    }
    public void onTrigger(Cell cell) {
        terrain.onTrigger(cell);
        onTriggerInternal(cell);
    }
    /**
     * Override this method in subclasses in order to augment the onEnter 
     * behavior of the decorated terrain.
     * @param event
     * @param agent
     * @param from
     * @param to
     */
    public void onEnterInternal(Event event, Agent agent, Cell from, Cell to) {
    }
    /**
     * Override this method in subclasses in order to augment the onExit 
     * behavior of the decorated terrain.
     * @param event
     * @param agent
     * @param from
     * @param to
     */
    public void onExitInternal(Event event, Agent agent, Cell from, Cell to) {
    }
    /**
     * Override this method in subclasses in order to augment the onFlyOver 
     * behavior of the decorated terrain.
     * @param event
     * @param cell
     * @param flier
     */
    public void onFlyOverInternal(Event event, Cell cell, InFlightItem flier) {
    }
    /**
     * Override this method in subclasses in order to augment the onDrop
     * behavior of the decorated terrain.
     * @param event
     * @param cell
     * @param item
     */
    public void onDropInternal(Event event, Cell cell, Item item) {
    }
    /**
     * Override this method in subclasses in order to augment the onTrigger
     * behavior of the decorated terrain.
     * @param cell
     */
    public void onTriggerInternal(Cell cell) {
    }
}
