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
package us.asciiroth.client.board;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import us.asciiroth.client.Registry;
import us.asciiroth.client.agents.AgentProxy;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Bag;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Effect;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.ModifiableSymbol;
import us.asciiroth.client.core.Piece;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.core.TerrainProxy;
import us.asciiroth.client.event.Events;

import com.google.gwt.user.client.Element;

public class Cell {
    
    /**
     * The board.
     */
    protected Board board;
    /**
     * The terrain for this cell;
     */
    protected Terrain terrain;
    /**
     * The x/column coordinate of this cell.
     */
    protected int x;
    /**
     * The y/row coordinate of this cell.
     */
    protected int y;
    /**
     * When was this cell last visited by the player, in millis
     * since the epoch? Used for breacrumb pathfinding.
     */
    protected long visited;
    
    
    private Element td;
    /**
     * Constructor for use of a cell as a map key only, where only
     * the equals and hashCode methods are used. 
     * @param x
     * @param y
     */
    Cell(int x, int y) {
        this.x = x;
        this.y = y;
    }
    /**
     * Full constructor. 
     * @param renderer - a view component that can render this cell.
     * @param board
     * @param x
     * @param y
     */
    Cell(Board board, Element td, int x, int y) {
        this.board = board;
        this.td = td;
        this.x = x;
        this.y = y;
    }
    
    public Cell init(Board board) {
        this.board = board;
        this.visited = 0;
        return this;
    }
    
    public Element getTd() {
        return td;
    }
    
    /**
     * 
     * @return  the board containing this cell
     */
    public Board getBoard() {
        return board;
    }
    /**
     * 
     * @return  the x/column coordinate of this cell
     */
    public int getX() {
        return x;
    }
    /**
     * 
     * @return  the y/row coordinate of this cell
     */
    public int getY() {
        return y;
    }
    /**
     * The timestamp of the last time the player visited this 
     * cell, during the current occupation of the board by the
     * player (the information is wiped out when the player 
     * leaves the board).
     * @return  the time in millis since the epoch (the higher
     *          the number, the more recently visited)
     */
    public long getVisited() {
        return visited;
    }
    /**
     * Are there effects (thrown or shot pieces) in this cell. This method will not create 
     * a bag for the cell as a side effect of the check, and so it preferable to using 
     * <code>getEffects().isEmpty()</code>.
     * 
     * @return  true if there are effects in this cell, false otherwise
     */
    public boolean hasNoEffects() {
        EffectBag effects = (EffectBag)board.effects.get(this);
        return (effects == null || effects.isEmpty());
    }
    /**
     * The thrown or shot objects currently over this cell.
     * @return  the effects currently occuping this cell.
     */
    public EffectBag getEffects() {
        EffectBag effects = board.effects.get(this);
        if (effects == null) {
            effects = new EffectBag(this);
            board.effects.add(this, effects);
        }
        return effects;
    }
    /**
     * Check to see if there are items in this cell. Does not create a bag for the 
     * cell as a side effect of the check, and so is preferable to <code>getBag().isEmpty()</code>.
     * 
     * @return  true if there are no items in this cell, false otherwise
     */
    public boolean isBagEmpty() {
        ItemBag bag = board.items.get(this);
        return (bag == null || bag.isEmpty());
    }
    /**
     * 
     * @return  the items lying on the ground in this cell
     */
    public ItemBag getBag() {
        ItemBag bag = board.items.get(this);
        if (bag == null) {
            bag = new ItemBag(this);
            board.items.add(this, bag);
        }
        return bag;
    }
    
    public void onSteppedOn(Event event, Cell agentLoc, Agent agent) {
        ItemBag bag = getBag();
        for (Bag<Item>.Entry<Item> entry : bag.asEntryList()) {
            entry.getPiece().onSteppedOn(event, agentLoc, agent);
        }
    }
    
    /**
     * @return  the agent currently occupying this square, or null if empty
     */
    public Agent getAgent() {
        return board.agents.get(this);
    }
    
    /**
     * Does this cell contain the player? This method is more effective than testing 
     * the agent using the <code>instanceof</code> operator because it accounts for 
     * the fact that the player may be wrapped by an <code>AgentProxy</code>. It is 
     * analogous to getApparentTerrain() in this regard.
     * 
     * @return  true if the agent is the player or a proxy that proxies the player
     */
    public boolean containsPlayer() {
        return (this.x == board.playerX && this.y == board.playerY); 
        /*
        Agent a = board.agents.get(this);
        if (a instanceof Player) {
            return true;
        }
        if (a instanceof AgentProxy) {
            return (((AgentProxy)a).getAgent() instanceof Player);
        }
        return false;
        */
    }
    
    /**
     * Set the agent occupying this square. To clear the cell of an agent, use
     * <code>removeAgent</code>. An existing agent on this square will be removed, 
     * so you must be careful when calling this method. The controller methods 
     * include logic for pushing agents, and similar behavior, that cannot be 
     * expressed here. 
     * 
     * @param agent
     * 
     */
    public void setAgent(Agent agent) {
        if (agent == null) {
            throw new RuntimeException("Can't set agent to null; use removeAgent");
        }
        Agent old = board.agents.get(this);
        removeAgent(old);
        board.agents.add(this, agent);
        if (agent instanceof Animated) {
            board.addAnimated(x, y, (Animated)agent);
        }
        // This only happens once, when the board is loaded, after that, moveAgentTo
        // is used.
        if (agent instanceof Player) {
            board.playerX = x;
            board.playerY = y;
            visited = new Date().getTime();
        }
        Events.get().fireCellChanged(this);
    }
    /**
     * Remove the agent current on this square. Safe to use outside of a controller
     * method method.
     * 
     * @param agent
     */
    public void removeAgent(Agent agent) {
        if (agent != null) {
            if (agent instanceof Animated) {
                board.removeAnimated(x, y, (Animated)agent);
            }
            board.agents.remove(this);
            Events.get().fireCellChanged(this);
        }
    }
    /**
     * Move an agent to another cell. This method is more efficient than removing
     * and then adding the agent to another cell, and should be used for true move
     * operations.
     * 
     * @param next  the cell to move the agent to
     * @param agent the agent to be moved
     */
    public void moveAgentTo(Cell next, Agent agent) {
        if (agent != null) {
            board.agents.remove(this);
            board.agents.add(next, agent);
            if (agent instanceof Animated) {
                board.moveAnimated(x, y, agent, next.getX(), next.getY());
            }
            // TODO: If any AgentProxy ever moves, this won't be sufficient
            if (agent instanceof Player) {
                board.playerX = next.getX();
                board.playerY = next.getY();
                next.visited = new Date().getTime();
            }
        }
        Events.get().fireCellChanged(this);
        Events.get().fireCellChanged(next);
    }
    
    public List<Cell> getAdjacentCells(CellFilter filter) {
        List<Cell> adjCells = new ArrayList<Cell>();
        for (int i=0, len = Direction.getAdjacentDirections().size(); i < len; ++i) {
            Direction dir = (Direction)Direction.getAdjacentDirections().get(i);
            Cell adj = getAdjacentCell(dir);
            if (adj != null && (filter == null || filter.matches(adj, dir))) {
                adjCells.add(adj);
            }
        }
        return adjCells;
    }
    
    /**
     * Get the cell adjacent to the current cell in the indicated direction. Returns null 
     * if the direction is up or down.
     * 
     * @param   direction - the direction in which the adjacent cell is located, 
     *                  relative to this cell
     * @return  the adjacent cell, or null if the direction is up or down
     */
    public Cell getAdjacentCell(Direction direction) {
        // 2/28/2008: Added vertical check, which means now up/down = null. 
        return (direction == null || direction.isVertical()) ? 
            null : board.getAdjacentCell(getX(), getY(), direction);
    }
    /**
     * Get the terrain of this cell.
     * @return  the terrain of this cell
     */
    public Terrain getTerrain() {
        return terrain;
    }
    
    /**
     * Get the terrain of this cell as it appears to the player. Terrain 
     * behavior is augmented through the use of the Decorator pattern, 
     * so the terrain returned from getTerrain is not always the terrain
     * as it is displayed to the user or as it behaves 
     * 
     * @return  the terrain for this cell or the proxied terrain, if the 
     *          terrain implements the TerrainProxy interface.
     */
    public Terrain getApparentTerrain() {
        if (terrain instanceof TerrainProxy) {
            return ((TerrainProxy)terrain).getProxiedTerrain();
        }
        return terrain;
    }
    /* Frack.
    public void setApparentTerrain(Terrain terrain) {
        if (terrain instanceof TerrainProxy) {
            setTerrain(proxied);
        } else {
            setTerrain(terrain);
        }
    }
    */
    
    /**
     * Get the symbol for this terrain, accounting for terrain proxying 
     * and the ability to show a different symbol when outside. 
     * @return  the symbol for the cell's terrain
     */
    public Symbol getApparentTerrainSymbol() {
        Terrain terrain = getApparentTerrain();
        if (terrain == null) {
            throw new RuntimeException("Terrain is not set at: " + x + ", " + y);
        }
        return  terrain.getSymbol();
    }
    
    public void setTerrain(Terrain newTerrain) {
        setTerrain(newTerrain, false);
    }
    
    /**
     * Set the terrain for this cell. If the new terrain is not a proxy, and 
     * the existing terrain is a proxy, then the final terrain will be a proxy 
     * with the same behavior, but the new terrain will be the proxied terrain.
     * From the player's perspective, the terrain will have changed but the 
     * decorated behavior will remain. If the new terrain is a proxy, then 
     * it will simply replace the existing terrain, whatever it is. But replacing 
     * one proxy with another proxy can be considered an error.
     * 
     * @param newTerrain
     * @param forceProxyReplace force any proxy in this cell to be replaced 
     *          (so far only the editor needs to do this)
     */
    public void setTerrain(Terrain newTerrain, boolean forceProxyReplace) {
        if (!forceProxyReplace && terrain instanceof TerrainProxy && !(newTerrain instanceof TerrainProxy)) {
            newTerrain = ((TerrainProxy)terrain).proxy(newTerrain);
            newTerrain = Registry.get().cache(newTerrain);
        }
        
        // Remove terrain or the terrain it wraps, if either is animated.
        if (terrain instanceof Animated) {
            board.removeAnimated(x, y, (Animated)terrain);
        }
        if (terrain instanceof TerrainProxy) {
            Terrain inner = ((TerrainProxy)terrain).getProxiedTerrain();
            if (inner instanceof Animated) {
                board.removeAnimated(x, y, (Animated)inner);
            }
        }
        // Add either terrain or the terrain it wraps, if either is animated.
        if (newTerrain instanceof Animated) {
            board.addAnimated(x, y, (Animated)newTerrain);
        }
        if (newTerrain instanceof TerrainProxy) {
            Terrain inner = ((TerrainProxy)newTerrain).getProxiedTerrain();
            if (inner instanceof Animated) {
                board.addAnimated(x, y, (Animated)inner);
            }
        }
        terrain = newTerrain;
        Events.get().fireCellChanged(this);
    }
    
    /**
     * Can the agent enter this cell, accounting both for the terrain type and the presence
     * of other agents, as well as the intent of the agent (attack player vs. just move 
     * while avoiding all other agents). This isn't absolutely perfect, but should account
     * for most situations. 
     * @param agentLoc
     * @param agent
     * @param targetPlayer
     * @return      true if the agent can move to the indicated cell
     */
    public boolean canEnter(Cell agentLoc, Agent agent, Direction dir, boolean targetPlayer) {
        // Failing as fast as possible here...
        if (!agent.canEnter(dir, agentLoc, this)) {
            return false;
        }
        if (!(getAgent() == null || (containsPlayer() && targetPlayer))) {
            return false;
        }
        if (!terrain.canEnter(agent, agentLoc, this, dir)) {
            return false;
        }
        return true;
    }
    
    /**
     * Accounting for the layering of pieces on this cell, what would the 
     * union of the pieces be in a symbol? 
     * @param piece
     * @param symbol
     * @return  a symbol showing the union of all pieces on the cell.
     */
    public ModifiableSymbol getCurrentSymbol(Piece piece, Symbol symbol) {
        ModifiableSymbol sym = new ModifiableSymbol();
        boolean outside = board.isOutside();
        
        if (piece instanceof Terrain) {
            sym.addSymbol(symbol, outside);
        } else {
            sym.addSymbol(getApparentTerrainSymbol(), outside);    
        }
        if (piece instanceof Item) {
            sym.addSymbol(symbol, outside);
        } else {
            Item item = (!isBagEmpty()) ? getBag().last() : null;
            sym.addPiece(item, outside);
        }
        
        // TODO:  If you do effects last, then fire looks good (appears on top of trees);
        // but bullets fly over and obscure agents, which is odd, and death effects
        // sometimes don't happen. If you do agent last, then the bullet/death stuff
        // is fixed, but you don't see fire on top of trees. You can't win.
        
        if (piece instanceof Agent) {
            sym.addSymbol(symbol, outside);
        } else {
            Agent agent = getAgent();
            sym.addPiece(agent, outside);
        }
        if (piece instanceof Effect) {
            sym.addSymbol(symbol, outside);
        } else {
            Effect effect = (!hasNoEffects()) ? getEffects().last() : null;
            sym.addPiece(effect, outside);
        }
        return sym;
    }
    @Override
    public int hashCode() {
        int result = 97;
        result += x;
        result += y;
        return result;
    }
    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        }
        if (!(obj instanceof Cell)) {
            return false;
        }
        Cell that = (Cell)obj;
        return (that.x == this.x && that.y == this.y);
    }
}    
