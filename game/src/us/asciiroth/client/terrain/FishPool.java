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

import static us.asciiroth.client.core.Color.SURF;
import static us.asciiroth.client.experimental.Attributes.AQUATIC;

import java.util.List;

import us.asciiroth.client.Registry;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.board.CellFilter;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.State;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.items.FishingPole;
import us.asciiroth.client.items.fish.Bass;
import us.asciiroth.client.items.fish.Carp;
import us.asciiroth.client.items.fish.Mackerel;
import us.asciiroth.client.items.fish.Perch;
import us.asciiroth.client.items.fish.Pike;
import us.asciiroth.client.items.fish.Salmon;
import us.asciiroth.client.items.fish.Sturgeon;
import us.asciiroth.client.items.fish.Trout;
import us.asciiroth.client.util.Util;

import com.google.gwt.user.client.Random;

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
            AQUATIC,
            state.isOn() ? 
                new Symbol("&prop;", SURF, terrain.getSymbol().getBackground(false)) :
                new Symbol("&#160;", SURF, terrain.getSymbol().getBackground(false))
        );
        this.terrain = terrain;
        this.state = state;
    }

    @Override
    public void onEnter(Event event, Agent agent, Cell from, Cell to, Direction dir) {
        Player player = event.getPlayer();
        Item item = event.getPlayer().getBag().getSelected();
        if (state.isOn()) {
            if (item instanceof FishingPole) {
                catchFish(event, player, to);
            }
        }
        super.onEnter(event, agent, from, to, dir);
    }
    
    private void catchFish(Event event, Player player, Cell to) {
        Item fish = selectFish();
        player.getBag().add(fish);
        Events.get().fireMessage(to, "You caught a "+fish.getName().toLowerCase()+"!");
        if ((Random.nextInt(100) < chanceToReplenish)) {
            turnOff(to);
        } else {
            to.setTerrain(terrain);
        }
    }
    
    private Item selectFish() {
        /*
            Carp        heal little             20
            Perch       heal a lot              20
            Pike        cure poison             15
            Mackerel    weapon(sword)           15
            Salmon      grenade                 15
            Bass        poison resistance       5
            Sturgeon    paralysis resistance    5
            Trout       theft resistance        5
         */
        int roll = Random.nextInt(100); // really should be R100+1
        if (roll < 20) {
            return (Item)Registry.get().getPiece(Carp.class);
        } else if (roll < 40) {
            return (Item)Registry.get().getPiece(Perch.class);
        } else if (roll < 55) {
            return (Item)Registry.get().getPiece(Pike.class);
        } else if (roll < 70) {
            return (Item)Registry.get().getPiece(Mackerel.class);
        } else if (roll < 85) {
            return (Item)Registry.get().getPiece(Salmon.class);
        } else if (roll < 90) {
            return (Item)Registry.get().getPiece(Bass.class);
        } else if (roll < 55) {
            return (Item)Registry.get().getPiece(Sturgeon.class);
        }
        return (Item)Registry.get().getPiece(Trout.class);
    }
    public boolean randomSeed() {
    	return true;
    }
    /**
     * When off, the fish pool periodically tests to see if it should go 
     * "on". When on, after a period, it turns off and moves.
     */
    public void onTick(Context ctx, Cell cell, int tick) {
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
            public boolean matches(Cell cell, Direction dir) {
                // We want the real terrain here, not the perceived terrain, because FishPool
                // destroys the terrain when it turns off, and that would delete any decorator
                // on the terrain itself.
                return (cell.getTerrain() == terrain);
            }
        });
        Cell to = TerrainUtils.getRandomCell(cells);
        if (to != null) {
            // Turn this cell into water or ocean. 
            cell.setTerrain(terrain);
            
            Terrain off = TerrainUtils.getTerrainOtherState(this, state);
            to.setTerrain(off);
        }
    }
    
    private void turnOn(Cell cell) {
        TerrainUtils.toggleCellState(cell, state);
    }
    
    /** Type serializer. */
    public static final Serializer<FishPool> SERIALIZER = new BaseSerializer<FishPool>() {
        public FishPool create(String[] args) {
            return new FishPool(unescTerrain(args[1]), State.byName(args[2]));
        }
        public FishPool example() {
            return new FishPool(new Water(), State.ON);
        }
        public String store(FishPool fp) {
            return Util.format("FishPool|{0}|{1}", esc(fp.terrain), fp.state.getName());
        }
        public String template(String type) {
            return "FishPool|{terrain}|{state}";
        }
        public String getTag() {
            return "Water Terrain";
        }
    };
}
