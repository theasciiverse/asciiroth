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

import us.asciiroth.client.Registry;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.HasColor;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.State;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.effects.InFlightItem;
import us.asciiroth.client.items.Bullet;
import us.asciiroth.client.util.Util;

/**
 * A terrain type that shoots rapidly in one direction, or randomly if no direction
 * is specified.
 *
 */
public class Shooter extends Impassable implements Terrain, Animated, HasColor {

    private final Direction direction;
    private final Color color;
    private final State state;
    private final Bullet bullet;
    
    /**
     * Constructor.
     * @param direction
     * @param color
     * @param state
     */
    private Shooter(Direction direction, Color color, State state) {
        super("Shooter", new Symbol("&alefsym;", Color.SALMON, Color.NEARBLACK)
            .setOutside(Color.SALMON, Color.BUILDING_WALL));
        if (color == null) {
            throw new RuntimeException("Shooter created without a color");
        }
        if (state == null) {
            throw new RuntimeException("Shooter created without a state");
        }
        this.direction = direction;
        this.color = color;
        this.state = state;
        this.bullet = (Bullet)Registry.get().getPiece(Bullet.class);
    }
    /** Constructor.
     * @param color
     * @param state
     */
    public Shooter(Color color, State state) {
        this(null, color, state);
    }
    public Color getColor() {
        return color;
    }
    @Override
    public void onFlyOver(Event event, Cell cell, InFlightItem flier) {
        // Allow this so bullets can leave.
        if (flier.getItem() != bullet) {
            event.cancel();
        }
    }
    @Override
    public void onDrop(Event event, Cell cell, Item item) {
        event.cancel();
    }
    @Override
    public void onTrigger(Cell cell) {
        TerrainUtils.toggleCellState(cell, state);
    }
    public void onTick(Cell cell, int tick) {
        if (tick % 5 == 0 && state.isOn()) {
            Event event = Game.get().createEvent((direction == null) ? 
                TerrainUtils.getRandomDirection(Direction.getAdjacentDirections()) : direction,
                false);
            Game.get().shootItem(event, cell, this.bullet, null);
        }
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new Serializer <Shooter>() {
        public Shooter create(String[] args) {
            if (args.length == 4) {
                return new Shooter(Direction.byName(args[1]), Color.byName(args[2]), State.byName(args[3]));
            } else if (args.length == 3) {
                return new Shooter(Color.byName(args[1]), State.byName(args[2]));
            }
            return null;
        }
        public String store(Shooter s) {
            if (s.direction == null) {
                return Util.format("Shooter|{0}|{1}", s.color.getName(), s.state.getName());
            }
            return Util.format("Shooter|{0}|{1}|{2}", s.direction.getName(), s.color.getName(), s.state.getName());
        }
        public Shooter example() {
            return new Shooter(Color.STEELBLUE, State.ON);
        }
        public String template(String key) {
            return "Shooter|{direction?}|{color}|{state}";
        }
    };
}
