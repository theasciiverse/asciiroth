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
import us.asciiroth.client.board.CellVisitor;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.ui.Log;

/**
 * For more intensive searches for targets, this visitor identifies the
 * closest viable option based on the <code>Targeting</code> parameters
 * supplied, in one pass through a region of the board. 
 * 
 * @see us.asciiroth.client.agents.AgentUtils
 *
 */
class TargetingVisitor implements CellVisitor {

    private Cell targeted;
    private Cell mostRecentlyVisited;
    private int distance;
    private Targeting targeting;
    
    void init(Targeting targeting) {
        this.targeted = null;
        this.mostRecentlyVisited = null;
        this.distance = 0;
        this.targeting = targeting;
    }
    Cell getTargetedCell() {
        return this.targeted;
    }
    int getTargetedCellDistance() {
        return distance;
    }
    Cell getAdjacentVisitedCell() {
        return this.mostRecentlyVisited;
    }
    public void visit(Cell cell, int range) {
        // Player or some other target has been found.
        if (targeted != null) {
            return;
        }
        // If the target is the player (either to attack or flee from), you've found it
        if ((targeting.getFleePlayer() || targeting.getAttackPlayer()) && cell.getAgent() instanceof Player) {
            targeted = cell;
            distance = range;
        } else if (targeting.getTrackPlayer() && range == 1) {
            Log.get().debug("Do track player and examining cell next to agent");
            // This prevents an NPE
            if (mostRecentlyVisited == null || cell.getVisited() > mostRecentlyVisited.getVisited()) {
                Log.get().debug("Most recently visited: " + cell.getVisited());
                mostRecentlyVisited = cell;
                distance = range;
            }
        }
    }
}
