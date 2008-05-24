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
import us.asciiroth.client.board.CellFilter;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Flags;
import us.asciiroth.client.core.Item;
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
public class EuclideanEngine extends AbstractTerrain implements Animated {
    
    private final State state;
    private Symbol[] SYMBOLS; // not created until activated
    
    /**
     * Constructor.
     * @param color
     * @param state
     */
    private EuclideanEngine(Color color, State state) {
        // It's really annoying you have to create and toss a symbol here
        super(color.getName() + " Euclidean Engine", color, new Symbol("&loz;", color)
            .setOutside(color, Color.BUILDING_FLOOR));
        this.state = state;
        if (state.isOn()) {
            SYMBOLS = new Symbol[] {
                new Symbol("&loz;", color).setOutside(color, Color.BUILDING_FLOOR),
                new Symbol("&loz;", Color.BLACK, color).setOutside(Color.BUILDING_FLOOR, color),
                new Symbol("&diams;", color).setOutside(color, Color.BUILDING_FLOOR)
            };
        }
    }
    public boolean canEnter(Agent agent, Cell from, Cell to, Direction direction) {
        return false;
    }
    public boolean canExit(Agent agent, Cell from, Cell to, Direction direction) {
        return false;
    }
    @Override
    public void onEnter(Event event, Agent agent, Cell from, Cell to, Direction dir) {
        event.cancel();
        if (state.isOff()) {
            Item item = event.getPlayer().getBag().getSelected();
            if (item instanceof EuclideanShard) {
                if (item.getColor() == color) {
                    event.getPlayer().getBag().remove(item);
                    TerrainUtils.toggleCellState(to, state);
                    powerEuclideanTransporter(event, to);
                } else {
                    Events.get().fireMessage(to, "The shard is not the right color for this engine");
                }
            } else if (!(item instanceof EmptyHanded)) {
                Events.get().fireMessage(to, "It isn't working, and the " + item.getName() + " doesn't seem to help");
            }
        }
    }
    
    public void onTick(Context ctx, Cell cell, int tick) {
        if (state.isOn()) {
            Events.get().fireRerender(cell, this, SYMBOLS[tick%3]);
        }
    }
    
    private void powerEuclideanTransporter(Event event, Cell lastActivated) {
        Flags flags = event.getPlayer().getFlags();
        if (flags.is(Flags.EUCLIDEAN_THREE)) {
            Cell cell = event.getBoard().find(new CellFilter() {
                public boolean matches(Cell cell, Direction dir) {
                    return (cell.getTerrain() instanceof EuclideanTransporter);
                }
            });
            Events.get().fireMessage(lastActivated, 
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
    public static final Serializer SERIALIZER = new Serializer<EuclideanEngine>() {
        public EuclideanEngine create(String[] args) {
            return new EuclideanEngine(Color.byName(args[1]), State.byName(args[2]));
        }
        public EuclideanEngine example() {
            return new EuclideanEngine(Color.STEELBLUE, State.OFF);
        }
        public String store(EuclideanEngine ee) {
            return Util.format("EuclideanEngine|{0}|{1}", ee.color.getName(), ee.state.getName());
        }
        public String template(String type) {
            return "EuclideanEngine|{color}|{state}";
        }
        public String getTag() {
            return "Puzzle Terrain";
        }
    };
}
