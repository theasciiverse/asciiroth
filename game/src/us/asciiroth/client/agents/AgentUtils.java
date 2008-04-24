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
package us.asciiroth.client.agents;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Effect;
import us.asciiroth.client.core.Piece;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.effects.InFlightItem;
import us.asciiroth.client.terrain.Impassable;
import us.asciiroth.client.util.Util;

import com.google.gwt.user.client.Random;

/**
 * Function library for various behavioral and related algorythms.
 * <p>
 * TODO: Want to remove public access, but need isTerrainViable until
 * canEnter/canExit are implemented. Also reduce visibility of isTerrainViable.
 *
 */
public class AgentUtils {
    
    private static int[] leftFirst = new int[] {-1, 1, -2, 2};
    private static int[] rightFirst = new int[] {1, -1, 2, -2};
    
    /**
     * Select a random direction. Will not include up or down.
     * @return  a randomly selected direction
     */
    static Direction getRandomDirection() {
        return (Direction)Direction.getAdjacentDirections().get(
            Random.nextInt(Direction.getAdjacentDirections().size())
        );
    }
    static Direction getPathTowardPlayer(Cell agentLoc, double maxDistance) {
        maxDistance *= maxDistance;
        Direction dir = getDirectionCloserToPlayer(agentLoc, maxDistance);
        if (dir != null) {
            if (isTerrainViable(agentLoc, dir)) {
                return dir;
            }
            int[] pathways = (Random.nextInt(2) == 0) ? leftFirst : rightFirst;
            for (int i=0; i < pathways.length; i++) {
                dir = getDirectionToSide(agentLoc, dir, pathways[i]);
                if (isTerrainViable(agentLoc, dir)) {
                    return dir;
                }
            }
        }
        // Hmm.
        if (dir != null && !isTerrainViable(agentLoc, dir)) {
            return null;
        }
        return dir;
    }
    /**
     * If the agent can't move directly at the player, it will try moving to the left
     * and to the right up to a couple of spaces. This gets agents around corners, 
     * quite nicely. It also includes a check for all the common reasons a cell would
     * be unpassable, and avoids those cells in its calculation, making the move much
     * more effective. This approach isn't perfect; being able to execute Terrain.onEnter() 
     * and examine the resulting event would be better (but there can be side effects), but 
     * it's easy given the current system, and it seems both efficient and effective.
     * @param agentLoc          the starting cell, where the agent is located
     * @param maxDistance       the maximum distance to look for the player
     * @return  direction that is closer to the player and navigable by the agent
     */
    static Direction getPathTowardPlayerOrRandom(Cell agentLoc, double maxDistance) {
        maxDistance *= maxDistance;
        Direction dir = getPathTowardPlayer(agentLoc, maxDistance);
        if (dir == null) {
            // Search for a random direction that's viable... this isn't perfect but gets the
            // job done. This number could be set by the agent, but it's not terribly 
            // interesting to do so
            for (int i=0; i < 4; i++) {
                dir = Util.getRandomDirection(Direction.getAdjacentDirections());
                if (isTerrainViable(agentLoc, dir)) {
                    return dir;
                }
            }
        }
        // Just return what you've got at this point.
        return dir;
    }
    private static Direction getDirectionCloserToPlayer(Cell agentLoc, double maxDistance) {
        Cell playerLoc = agentLoc.getBoard().getCurrentCell();
        double dist = Double.MAX_VALUE;
        Direction found = null;
        for (int i=0, len = Direction.getAdjacentDirections().size(); i < len; ++i) {
            Direction dir = (Direction)Direction.getAdjacentDirections().get(i);
            Cell adjacentCell = agentLoc.getAdjacentCell(dir);
            if (adjacentCell != null) {
                double adjDist = getDistance(
                    adjacentCell.getX(), adjacentCell.getY(), 
                    playerLoc.getX(), playerLoc.getY()
                );
                if (adjDist < dist ) {
                    dist = adjDist;
                    found = dir;
                }
            }
        }
        return (dist <= maxDistance) ? found : null;
    }
    private static double getDistance(int x1, int y1, int x2, int y2) {
        int disX = x1 - x2;
        int disY = y1 - y2;
        return ((disX * disX) + (disY * disY));
    }
    public static boolean isTerrainViable(Cell location, Direction dir) {
        Cell cell = location.getAdjacentCell(dir);
        if (cell == null) {
            return false;
        }
        if (cell.getAgent() != null && !(cell.getAgent() instanceof Player)) {
            return false;
        }
        Terrain terrain = cell.getApparentTerrain();
        // NOTE: Of course, if the player runs into the water, and the agent
        // doesn't follow, because said agent is being a sissy about getting wet,
        // that's pretty silly. If *not* following the player, then you wonder 
        // why the agent is playing in the surf, or whatever.
        
        // TODO: Another good one is that fliers should be able to go right over water,
        // which this doesn't allow for. The only sure fix is to augment canEnter/canExit.
        if (terrain instanceof Impassable) {
            return false;
        }
        // How well does this work? The cell isn't always occupied by ammunition.
        // But every once in awhile this causes an agent to do something brilliant: 
        // it will step to the side of the line of fire.
        if (!cell.hasNoEffects()) {
            for (int i=0; i < cell.getEffects().size(); i++) {
                Effect e = cell.getEffects().get(i);
                if (e instanceof InFlightItem) {
                    if (((InFlightItem)e).isTransient()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
    
    static Direction getDirectionToSide(Cell agentLoc, Direction dir, int step) {
        int index = Direction.getAdjacentDirections().indexOf(dir);
        int side = index + step;
        if (side < 0) {
            side += 8;
        } else if (side > 7) {
            side -= 8;
        }
        return Direction.getAdjacentDirections().get(side);
    }
    
    /**
     * Starting to work on code to find targets. We have a number of ideas that 
     * involve agents finding other things on the map besides the player. This is
     * not a high priority, however, as I can easily envision a 1.0 game without this.
     *
     */
    static void locateTarget(Piece... targets) {
        
    }
    
}
