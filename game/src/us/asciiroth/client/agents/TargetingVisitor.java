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

import us.asciiroth.client.board.BoardVisitor;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Player;

/**
 * For more intensive searches for targets, this visitor identifies the
 * closest viable option based on the <code>Targeting</code> parameters
 * supplied, in one pass through a region of the board. 
 * 
 * @see us.asciiroth.client.agents.AgentUtils
 *
 */
class TargetingVisitor implements BoardVisitor {

    private Cell mostRecentlyVisited;
    private Cell targeted;
    private int distance;
    private Targeting targeting;
    
    void init(Targeting targeting) {
        this.targeted = null;
        this.mostRecentlyVisited = null;
        this.targeting = targeting;
    }
    Cell getTargetedCell() {
        return this.targeted;
    }
    int getTargetedCellDistance() {
        return distance;
    }
    Cell getMostRecentlyVisitedCell() {
        return this.mostRecentlyVisited;
    }
    public boolean visit(Cell cell, int range) {
        if ((targeting.getFleePlayer() || targeting.getAttackPlayer()) && cell.getAgent() instanceof Player) {
            distance = range;
            targeted = cell;
            return true; // simply to stop iteration
        }
        if (range == 1 && targeting.getTrackPlayer() && cell.getVisited() != 0) {
            if (mostRecentlyVisited == null || 
                cell.getVisited() > mostRecentlyVisited.getVisited()) {
                mostRecentlyVisited = cell;
            }
        }
        return false;
    }
}
