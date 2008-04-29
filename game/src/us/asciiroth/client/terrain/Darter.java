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
import us.asciiroth.client.items.PoisonDart;
import us.asciiroth.client.util.Util;

/**
 * A terrain type that shoots poison darts in one direction, or randomly if 
 * no direction is specified. 
 *
 */
public class Darter extends Impassable implements Terrain, Animated, HasColor {

    private final Direction direction;
    private final Color color;
    private final State state;
    private final PoisonDart dart;
    
    /**
     * Constructor.
     * @param direction
     * @param color
     * @param state
     */
    private Darter(Direction direction, Color color, State state) {
        super("Darter", new Symbol("&alefsym;", Color.SALMON, Color.NEARBLACK)
            .setOutside(Color.SALMON, Color.BUILDING_WALL));
        if (color == null) {
            throw new RuntimeException("Darter created without a color");
        }
        if (state == null) {
            throw new RuntimeException("Darter created without a state");
        }
        this.direction = direction;
        this.color = color;
        this.state = state;
        this.dart = (PoisonDart)Registry.get().getPiece(PoisonDart.class);
    }
    /** Constructor.
     * @param color
     * @param state
     */
    public Darter(Color color, State state) {
        this(null, color, state);
    }
    public Color getColor() {
        return color;
    }
    @Override
    public void onFlyOver(Event event, Cell cell, InFlightItem flier) {
        // Allow this so darts can leave.
        if (flier.getItem() != dart) {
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
            Game.get().shootItem(event, cell, this.dart, null);
        }
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new Serializer <Darter>() {
        public Darter create(String[] args) {
            return (args.length == 4) ?
                new Darter(Direction.byName(args[1]), Color.byName(args[2]), State.byName(args[3])) :
                new Darter(Color.byName(args[1]), State.byName(args[2]));
        }
        public String store(Darter s) {
            return (s.direction == null) ?
                Util.format("Darter|{0}|{1}", s.color.getName(), s.state.getName()) :
                Util.format("Darter|{0}|{1}|{2}", s.direction.getName(), s.color.getName(), s.state.getName());
        }
        public Darter example() {
            return new Darter(Color.STEELBLUE, State.ON);
        }
        public String template(String key) {
            return "Darter|{direction?}|{color}|{state}";
        }
    };
}
