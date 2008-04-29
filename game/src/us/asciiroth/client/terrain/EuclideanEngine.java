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

import us.asciiroth.client.board.BoardSelector;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Flags;
import us.asciiroth.client.core.HasColor;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Piece;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.State;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.items.EmptyHanded;
import us.asciiroth.client.items.EuclideanShard;
import us.asciiroth.client.util.Util;

/**
 * When activated, fires a color event. This is intended to be tied in to the 
 * use of the Euclidean Transporter, a difficult-to-activate piece that is 
 * the endgame for the TOA scenario.
 */
public class EuclideanEngine extends AbstractTerrain implements HasColor, Animated {
    
    private final Color color;
    private final State state;
    private Symbol[] SYMBOLS; // not created until activated
    
    /**
     * Constructor.
     * @param color
     * @param state
     */
    private EuclideanEngine(Color color, State state) {
        // It's really annoying you have to create and toss a symbol here
        super(color.getName() + " Euclidean Engine", new Symbol("&loz;", color)
            .setOutside(color, Color.BUILDING_FLOOR));
        this.color = color;
        this.state = state;
        if (state.isOn()) {
            SYMBOLS = new Symbol[] {
                new Symbol("&loz;", color).setOutside(color, Color.BUILDING_FLOOR),
                new Symbol("&loz;", Color.BLACK, color).setOutside(Color.BUILDING_FLOOR, color),
                new Symbol("&diams;", color).setOutside(color, Color.BUILDING_FLOOR)
            };
        }
    }
    public Color getColor() {
        return this.color;
    }
    public boolean canEnter(Agent agent, Direction direction, Cell from, Cell to) {
        return false;
    }
    public boolean canExit(Agent agent, Direction direction, Cell from, Cell to) {
        return false;
    }
    @Override
    public void onEnter(Event event, Agent agent, Cell from, Cell to) {
        event.cancel();
        if (state.isOff()) {
            Item item = event.getPlayer().getBag().getSelected();
            if (item instanceof EuclideanShard) {
                if (((HasColor)item).getColor() == color) {
                    event.getPlayer().getBag().remove(item);
                    TerrainUtils.toggleCellState(to, state);
                    powerEuclideanTransporter(event, to);
                } else {
                    event.addMessage(to, "The shard is not the right color for this engine");
                }
            } else if (!(item instanceof EmptyHanded)) {
                event.addMessage(to, "It isn't working, and the " + item.getName() + " doesn't seem to help");
            }
        }
    }
    
    public void onTick(Cell cell, int tick) {
        if (state.isOn()) {
            Events.get().fireRerender(cell, this, SYMBOLS[tick%3]);
        }
    }
    
    private void powerEuclideanTransporter(Event event, Cell lastActivated) {
        Flags flags = event.getPlayer().getFlags();
        if (flags.is(Flags.EUCLIDEAN_THREE)) {
            Cell cell = event.getBoard().find(new BoardSelector() {
                public boolean matches(Cell cell) {
                    return (cell.getTerrain() instanceof EuclideanTransporter);
                }
            });
            event.addMessage(lastActivated, 
                "As the last engine starts, the Euclidean Transporter also powers up.");
            TerrainUtils.toggleCellState(cell, State.OFF);
        } else if (flags.is(Flags.EUCLIDEAN_TWO)) {
            flags.add(Flags.EUCLIDEAN_THREE, false);
        } else if (flags.is(Flags.EUCLIDEAN_ONE)) {
            flags.add(Flags.EUCLIDEAN_TWO, false);
        } else {
            flags.add(Flags.EUCLIDEAN_ONE, false);
        }
    }
    
    /** Type serializer. */
    public static final Serializer SERIALIZER = new Serializer() {
        public Piece create(String[] args) {
            return new EuclideanEngine(Color.byName(args[1]), State.byName(args[2]));
        }
        public Piece example() {
            return new EuclideanEngine(Color.STEELBLUE, State.OFF);
        }
        public String store(Piece piece) {
            EuclideanEngine ee = (EuclideanEngine)piece;
            return Util.format("EuclideanEngine|{0}|{1}", ee.color.getName(), ee.state.getName());
        }
        public String template(String type) {
            return "EuclideanEngine|{color}|{state}";
        }
    };
}
