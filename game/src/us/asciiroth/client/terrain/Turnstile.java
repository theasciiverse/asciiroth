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
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.ColorListener;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Piece;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.effects.InFlightItem;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.util.Util;

/**
 * Creates a one-way passage to either the west or the east. Agent must enter 
 * straight on, like a door, but once inside, you must move east or west, and 
 * you can't go back the way you came. Pushables can be pushed through a 
 * turnstile, but they follow the same rules. Flashes its trigger color.
 * <p>
 * TODO: Should subclass AbstractTerrain
 *
 */
public class Turnstile extends AbstractPiece implements Animated, ColorListener, Terrain {

    private final Direction direction;
    private final Color color;
    private final Symbol coloredSymbol;
    
    /**
     * Constructor.
     * @param direction
     * @param color
     */
    private Turnstile(Direction direction, Color color) {
        super("Turnstile", 
            (direction == Direction.WEST) ? 
                new Symbol("&#171;", Color.WHITE, Color.BLACK).setOutside(Color.BLACK, Color.BUILDING_FLOOR) :
                new Symbol("&#187;", Color.WHITE, Color.BLACK).setOutside(Color.BLACK, Color.BUILDING_FLOOR)
        );
        if (direction != Direction.WEST && direction != Direction.EAST) {
            throw new RuntimeException("Turnstiles must specify west/east travel");
        }
        this.coloredSymbol = (direction == Direction.WEST) ?
            new Symbol("&#171;", color) :
            new Symbol("&#187;", color);
        this.direction = direction;
        this.color = color;
    }
    public Color getColor() {
        return color;
    }
    public void colorEvent(Cell cell) {
        Terrain newTerrain = TerrainUtils.getTerrainWithReverseDirection(cell, direction);
        cell.setTerrain(newTerrain);
    }
    /**
     * Get the direction this turnstile allows an agent to move (east or west), 
     * without the ability to return. 
     * @return  the one-way direction of the turnstile.
     */
    public Direction getDirection() {
        return direction;
    }
    public boolean canEnter(Agent agent, Direction direction, Cell from, Cell to) {
        return ((this.direction == Direction.WEST && direction == Direction.WEST) ||
                (this.direction == Direction.EAST && direction == Direction.EAST));
    }
    public boolean canExit(Agent agent, Direction direction, Cell from, Cell to) {
        return (direction == Direction.WEST || direction == Direction.EAST);
    }
    public void onEnter(Event event, Agent agent, Cell from, Cell to) {
        if (!canEnter(agent, event.getDirection(), from, to)) {
            event.cancel();
        }
    }
    public void onExit(Event event, Agent agent, Cell from, Cell to) {
        if (!canExit(agent, event.getDirection(), from, to)) {
            event.cancel();
        }
    }
    public void onFlyOver(Event event, Cell cell, InFlightItem flier) {
        if (!canEnter(null, event.getDirection(), null, null)) {
            event.cancel();
        }
    }
    public void onDrop(Event event, Cell cell, Item item) {
    }
    public void onTick(Cell cell, int tick) {
        if (tick % 30 == 0) {
            Events.get().fireRerender(cell, this, symbol);
        } else if (tick % 15 == 0) {
            Events.get().fireRerender(cell, this, coloredSymbol);
        }
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new Serializer() {
        public Piece create(String[] args) {
            return new Turnstile(Direction.byName(args[1]), Color.byName(args[2]));
        }
        public String store(Piece piece) {
            Turnstile t = (Turnstile)piece;
            return Util.format("Turnstile|{0}|{1}", t.direction.getName(), t.color.getName());
        }
        public Piece example() {
            return new Turnstile(Direction.WEST, Color.STEELBLUE);
        }
        public String template(String key) {
            return "Turnstile|{direction}|{color}";
        }
    };
}
