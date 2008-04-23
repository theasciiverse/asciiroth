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
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.State;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.terrain.compound.StandIn;

public class TerrainUtil {

    /**
     * Not very swift, creates a stand-in piece in order to cache it. 
     * @param cell
     * @param newTerrain
     * @param duration
     * @return
     */
    public static StandIn getStandInTerrain(Cell cell, Terrain newTerrain, int duration) {
        StandIn si = new StandIn(newTerrain, cell.getTerrain(), duration);
        String s = StandIn.SERIALIZER.store(si);
        si = (StandIn)Registry.get().getPiece(s);
        return si;
    }
    
    public static Terrain getTerrainOtherState(Terrain terrain, State state) {
        String key = Registry.get().getKey(terrain);
        if (state.isOn()) {
            key = key.replaceAll("\\bon\\b", "off");
        } else {
            key = key.replaceAll("\\boff\\b", "on");
        }
        return (Terrain)Registry.get().getPiece(key);
    }
    /**
     * Given a cell with a terrain that has a direction as part of its key, 
     * change the terrain in that cell so that its direction is now the opposite
     * of what it was. For example, a <code>Turnstile</code> pointing to the 
     * east would be changed to point to the west.
     * <p>
     * TODO: This would be more straightforward if there were a HasDirection 
     * interface, although I'm not sure I want to create one of these for every
     * bit of state that terrain can have.
     * <p>
     * @param cell  the target cell
     * @param dir   the current direction of the terrain
     */
    public static void reverseTerrainDirection(Cell cell, Direction dir) {
        String key = Registry.get().getKey(cell.getTerrain());
        String[] parts = key.split(dir.getName());
        key = parts[0] + dir.getReverseDirection().getName() + parts[1];
        Terrain terrain = (Terrain)Registry.get().getPiece(key);
        cell.setTerrain(terrain);
    }
    
}
