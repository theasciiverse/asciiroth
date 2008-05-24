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

import us.asciiroth.client.Registry;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.board.CellVisitor;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Effect;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Flags;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.State;
import us.asciiroth.client.effects.InFlightItem;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.items.PurpleMushroom;
import us.asciiroth.client.items.fish.Fish;

import com.google.gwt.user.client.Random;

/**
 * Function library for various movement and related algorythms.
 *
 */
public class AgentUtils {
    
    private static TargetingVisitor visitor = new TargetingVisitor();
    
    private static int[] LEFT_FIRST = new int[] {-1, 1, -2, 2, -3, 3};
    private static int[] RIGHT_FIRST = new int[] {1, -1, 2, -2, 3, -3};

    /**
     * The player has done something that will change perception of the
     * adjacent cells. This is essentially like "moving in place".
     * 
     * @param context
     */
    public static void updateAdjacent(final Context context) {
        context.getBoard().visitRange(context.getBoard().getCurrentCell(), 3, true, new CellVisitor() {
            public void visit(Cell cell, int range) {
                cell.getTerrain().onNotAdjacentTo(context, cell);
                cell.getTerrain().onAdjacentTo(context, cell);
            }
        });
    }
    
    public static void turnToStone(Cell agentLoc, Agent agent, Color color) {
        if (!(agent instanceof Statue)) {
            if (agent instanceof Player) {
                Player player = (Player)agent;
                if (testResistance(player, Flags.PARALYSIS_RESISTANT)) {
                    return;
                }
            }
            Statue s = Registry.get().cache(new Statue(agent, color));
            agentLoc.setAgent(s);
        }
    }
    
    public static void heal(Event event, Item healer, int amount) {
        Player player = event.getPlayer();
        int currentValue = player.changeHealth(0);
        if (player.getFlags().is(Flags.POISONED)) {
            event.cancel("You can't heal, you're poisoned.");
        } else if (currentValue == Player.MAX_HEALTH) {
            if (healer instanceof Fish) {
                event.cancel("However, it did nothing for your health");
            } else {
                event.cancel("You're at full health already; let's skip it.");    
            }
        } else {
            int newValue = player.changeHealth(-50);
            Events.get().fireMessage(event.getBoard().getCurrentCell(),
                "Healed " + (newValue-currentValue) + " points.");
            player.getBag().remove(healer);
        }
    }
    
    public static void curePoison(Event event, Item healer) {
        Player player = event.getPlayer();
        if (player.getFlags().not(Flags.POISONED)) {
            if (healer instanceof PurpleMushroom) {
                event.cancel("Let's not eat strange fungus until we're really desperate, shall we?");    
            } else {
                event.cancel("If you were poisoned, this would have cured it");
            }
        } else {
            player.getFlags().remove(Flags.POISONED);
            Events.get().fireModalMessage("The sick feeling goes away. ");
            player.getBag().remove(healer);
        }
    }

    public static boolean testResistance(Player player, String resistance) {
        if (player.getFlags().is(resistance)) {
            if (Random.nextInt(100) < 20) {
                player.getFlags().remove(resistance);
            }
            return true;
        }
        return false;
    }
    
    public static Agent getAgentOtherState(Agent agent, State state) {
        String key = Registry.get().getKey(agent);
        if (state.isOn()) {
            key = key.replaceAll("\\bon\\b", "off");
        } else {
            key = key.replaceAll("\\boff\\b", "on");
        }
        return (Agent)Registry.get().getPiece(key);
    }
    
    /**
     * Given targeting information, devise the best possible direction to move. The 
     * targeting parameter object contains many flags for altering both the target
     * and the strategy for alternate targets, etc. 
     * @param agentLoc
     * @param agent
     * @param targeting
     * @return  best possible direction (can return null if piece won't select a random 
     *          direction or is trapped)
     */
    public static Direction findPathToTarget(final Cell agentLoc, final Agent agent, final Targeting targeting) {
        Direction dir = null;
        if (targeting.targetsPlayerOnly()) {
            dir = fastDirectionToPlayer(agentLoc, agentLoc.getBoard().getCurrentCell(), targeting);
        } else {
            visitor.init(targeting);
            agentLoc.getBoard().visitRange(agentLoc, targeting.getRange(), false, visitor);
            dir = getDirectionTowardTarget(agentLoc, visitor.getTargetedCell());
        }
        if (dir != null) {
            // Agent is running away, so reverse the diretion before determining some
            // kind of path to flee.
            // TODO: The only time the agent shouldn't flee is when the player is standing
            // right next to it, then it should give up and attack... maybe. Depends on 
            // whether it's trapped or not...
            if (targeting.getFleePlayer() || visitor.getTargetedCellDistance() < targeting.getDistance()) {
                dir = dir.getReverseDirection();
            }
            dir = findPathInDirection(agentLoc, agent, dir, targeting);
            if (dir != null) {
                return dir;
            }
        }
        if (targeting.getTrackPlayer()) {
            dir = getDirectionTowardTarget(agentLoc, visitor.getMostRecentlyVisitedCell());
            if (dir != null && isMoveViable(agentLoc, dir, agent, targeting.getAttackPlayer())) {
                return dir;
            }
        }
        if (targeting.getMoveRandom()) {
            dir = getRandomDirection();
            if (dir != null && isMoveViable(agentLoc, dir, agent, targeting.getAttackPlayer())) {
                return dir;
            }
        }
        return null;
    }
    
    /**
     * When agents fire weapons they are always trying to hit the player, regardless of intervening
     * terrain, so this simpler method is more accurate (e.g., they'll shoot over lava and water).
     * @param agentLoc
     * @param agent
     * @param targeting
     * @return  direction toward which to fire
     */
    public static Direction findShootingPathToTarget(final Cell agentLoc, final Agent agent, final Targeting targeting) {
        Direction dir = fastDirectionToPlayer(agentLoc, agentLoc.getBoard().getCurrentCell(), targeting);
        return dir;
                
    }
    
    /**
     * Given targeting information and a desired direction to move in, return a direction that is the 
     * closes the agent can get to moving in the desired direction. 
     * @param agentLoc
     * @param agent
     * @param direction
     * @param targeting
     * @return          the closest direction to the indicated direction that the agent is able to move 
     */
    public static Direction findPathInDirection(Cell agentLoc, Agent agent, Direction direction, Targeting targeting) {
        if (isMoveViable(agentLoc, direction, agent, targeting.getAttackPlayer())) {
            return direction;
        }
        int[] pathways = (Random.nextInt(2) == 0) ? LEFT_FIRST : RIGHT_FIRST;
        for (int i=0; i < pathways.length; i++) {
            direction = getDirectionToSide(agentLoc, direction, pathways[i]);
            if (isMoveViable(agentLoc, direction, agent, targeting.getAttackPlayer())) {
                return direction;
            }
        }
        return null;
    }
    
    /**
     * Select a random direction. Will not include up or down.
     * @return  a randomly selected direction
     */
    private static Direction getRandomDirection() {
        return (Direction)Direction.getAdjacentDirections().get(
            Random.nextInt(Direction.getAdjacentDirections().size())
        );
    }
    
    /**
     * This is basically an even cleverer version of Cell.canEnter() that prevents 
     * agents from moving into bullets. If you accepted that this should always be
     * true (but some agents like tumbleweeds, I don't think that's the case), then
     * you  wouldn't need this method.
     * @param from
     * @param dir
     * @param agent
     * @param targetPlayer
     * @return  true if the agent can move in the indicated direction, including a move
     *          into the player to attack, if relevant to the agent's targeting; false
     *          otherwise
     */
    private static boolean isMoveViable(Cell from, Direction dir, Agent agent, boolean targetPlayer) {
        Cell next = from.getAdjacentCell(dir);
        if (next == null) {
            return false;
        }
        if (!from.getTerrain().canExit(agent, dir, from, next)) {
            return false;
        }
        if (!next.canEnter(next, agent, dir, targetPlayer)) {
            return false;
        }
        // How well does this work? The cell isn't always occupied by ammunition.
        // But every once in awhile this causes an agent to do something brilliant: 
        // it will step to the side of the line of fire.
        if (!next.hasNoEffects()) {
            for (int i=0; i < next.getEffects().size(); i++) {
                Effect e = next.getEffects().get(i);
                if (e instanceof InFlightItem) {
                    if (((InFlightItem)e).isTransient()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
    
    private static Direction getDirectionToSide(Cell agentLoc, Direction dir, int step) {
        int index = Direction.getAdjacentDirections().indexOf(dir);
        int side = index + step;
        if (side < 0) {
            side += 8;
        } else if (side > 7) {
            side -= 8;
        }
        return Direction.getAdjacentDirections().get(side);
    }
    
    public static Direction fastDirectionToPlayer(Cell agentLoc, Cell target, Targeting targeting) {
        // TODO: This formula doesn't actually figure out the distance... you have to 
        // take the square root or something.
        int distance = targeting.getRange();
        
        distance *= distance;
        int x1 = agentLoc.getX();
        int y1 = agentLoc.getY();
        int x2 = target.getX();
        int y2 = target.getY();
        int disX = x1 - x2;
        int disY = y1 - y2;
        
        return (((disX * disX) + (disY * disY)) <= distance) ? 
            getDirectionTowardTarget(agentLoc, target) : null;
    }
    
    // The fastest version of this I can come up with.
    public static Direction getDirectionTowardTarget(Cell agentLoc, Cell target) {
        if (target == null) {
            return null;
        }
        int x1 = agentLoc.getX();
        int y1 = agentLoc.getY();
        
        int x2 = target.getX();
        int y2 = target.getY();
        
        // Log.get().debug("x1: " + x1 + ", y1: " +y1+"; x2: " + x2+", y2: " +y2);

        if (x1 == x2 && y1 < y2) {
            return Direction.SOUTH;
        } else if (x1 == x2 && y1 > y2) {
            return Direction.NORTH;
        } else if (x1 < x2 && y1 == y2) {
            return Direction.EAST;
        } else if (x1 > x2 && y1 == y2) {
            return Direction.WEST;
        } else if (x1 > x2 && y1 > y2) {
            return Direction.NORTHWEST;
        } else if (x1 < x2 && y1 < y2) {
            return Direction.SOUTHEAST;
        } else if (x1 < x2 && y1 > y2) {
            return Direction.NORTHEAST;
        } else {
            return Direction.SOUTHWEST;
        }
    }
}
