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

import com.google.gwt.user.client.Random;
import java.util.List;
import us.asciiroth.client.Registry;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.board.CellFilter;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.State;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.items.BlueRing;
import us.asciiroth.client.items.FishingPole;
import us.asciiroth.client.items.Salmon;
import us.asciiroth.client.util.Util;

/** 
 * Uncrossable water that can yield a fish, and that evolves the terrain
 * to move this capability around any nearby water. Must be a decorator to 
 * work for both water and ocean; implements the same behavior as <code>
 * LowImpassableTerrain</code>.  
 * 
 */
public class FishPool extends LowImpassableTerrain implements Animated {
    
    private final Terrain terrain;
    private final State state;

    private int chanceToGoOn = 20;
    private int chanceToGoOff = 40;
    private int chanceToReplenish = 70;
    
    /**
     * Constructor
     * @param terrain   the terrain this fishing spot mimics
     * @param state     the state of this instance
     */
    private FishPool(Terrain terrain, State state) {
        super(
            state.isOn() ?
                terrain.getName()+" with Fish" : 
                terrain.getName(),
            state.isOn() ? 
                new Symbol("&prop;", Color.SURF, terrain.getSymbol().getBackground(false)) :
                new Symbol("&#160;", Color.SURF, terrain.getSymbol().getBackground(false))
        );
        this.terrain = terrain;
        this.state = state;
    }

    @Override
    public void onEnter(Event event, Agent agent, Cell from, Cell to) {
        Player player = event.getPlayer();
        Item item = event.getPlayer().getBag().getSelected();
        if (item instanceof BlueRing) {
            event.addMessage(to, "Something brushes against you");
        } else {
            event.cancel();
            if (state.isOn()) {
                if (item instanceof FishingPole) {
                    Item salmon = selectFish();
                    player.getBag().add(salmon);
                    event.addMessage(to, "You caught a fish!");
                    if ((Random.nextInt(100) < chanceToReplenish)) {
                        turnOff(to);
                    } else {
                        to.setTerrain(terrain);
                    }
                }
            }
        }
    }
    
    @Override
    public void onExit(Event event, Agent agent, Cell from, Cell to) {
        Item item = event.getPlayer().getBag().getSelected();
        if (item instanceof BlueRing) {
            return;
        }
        super.onExit(event, agent, from, to);
    }
    
    /**
     * When off, the fish pool periodically tests to see if it should go 
     * "on". When on, after a period, it turns off and moves.
     */
    public void onTick(Cell cell, int tick) {
        if (tick%8 != 0) {
            return;
        }
        boolean changeState = (state.isOn()) ?
            (Random.nextInt(100) < chanceToGoOff) :
            (Random.nextInt(100) < chanceToGoOn);
        if (!changeState) {
            return;
        }
        if (state.isOn()) {
            turnOff(cell);
        } else {
            turnOn(cell);
        }
    }
    
    private void turnOff(Cell cell) {
        // Turning off, the piece also moves.
        List<Cell> cells = cell.getAdjacentCells(new CellFilter() {
            public boolean matches(Cell cell) {
                // We want the real terrain here, not the perceived terrain, because FishPool
                // destroys the terrain when it turns off, and that would delete any decorator
                // on the terrain itself.
                return (cell.getTerrain() == terrain);
            }
        });
        Cell to = Util.getRandomCell(cells);
        if (to != null) {
            // Turn this cell into water or ocean. 
            cell.setTerrain(terrain);
            
            // TODO: If we had HasState, we wouldn't have to pass in state.
            Terrain off = TerrainUtil.getTerrainOtherState(this, state);
            to.setTerrain(off);
        }
    }
    
    private void turnOn(Cell cell) {
        Util.toggleCellState(cell, state);
    }
    
    private Item selectFish() {
        return (Item)Registry.get().getPiece(Salmon.class);
    }
    
    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<FishPool>() {
        public FishPool create(String[] args) {
            Terrain appearsAs = unescTerrain(args[1]);
            return new FishPool(appearsAs, State.byName(args[2]));
        }
        public FishPool example() {
            return new FishPool(new Water(), State.ON);
        }
        public String store(FishPool fp) {
            String terrain = esc(fp.terrain);
            return Util.format("FishPool|{0}|{1}", terrain, fp.state.getName());
        }
        public String template(String type) {
            return "FishPool|{terrain}|{state}";
        }
    };
}
