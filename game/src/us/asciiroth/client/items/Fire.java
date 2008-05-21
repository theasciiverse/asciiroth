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
package us.asciiroth.client.items;

import us.asciiroth.client.Registry;
import us.asciiroth.client.agents.Thermadon;
import us.asciiroth.client.agents.npc.NPC;
import us.asciiroth.client.agents.trees.Stump;
import us.asciiroth.client.agents.trees.Tree;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.AbstractPiece;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Effect;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.terrain.Ice;
import us.asciiroth.client.terrain.Snow;

/**
 * Fire that usually comes as a side-effect of an exploding fireball.
 * As well as doing a lot of damage to most agents, including the player
 * (exceptions include LavaWorms and Thermadons), fire will also melt snow
 * and ice, and burn up trees into tree stumps. 
 *
 */
public class Fire extends AbstractPiece implements Animated, Effect {

    private static final Symbol[] SYMBOLS = new Symbol[] {
        new Symbol("&omega;", Color.RED),
        new Symbol("&omega;", Color.ORANGE),
        new Symbol("&omega;", Color.RED),
        new Symbol("&omega;", Color.YELLOW)
    };
    
    private Fire() {
        super("Fire", SYMBOLS[0]);
    }
    public boolean isTransient() {
        return true;
    }
    public void onTick(Context ctx, Cell cell, int tick) {
        Agent agent = cell.getAgent();
        if (tick < 5) {
            if (agent != null && 
                !(agent instanceof Thermadon) && 
                !(agent instanceof NPC)) {
                Game.get().damage(cell, agent, CombatStats.FIRE_DAMAGE);
            }
            Events.get().fireRerender(cell, this, SYMBOLS[tick%4]);
        } else {
            cell.getEffects().remove(this);
            
            // Fire causes some further changes to terrain.
            if (agent instanceof Tree) {
                cell.removeAgent(agent);
                cell.setAgent((Stump)Registry.get().getPiece(Stump.class));
            }
            if (cell.getTerrain() instanceof Ice) {
                Ice ice = (Ice)cell.getTerrain();
                // In order to prevent the player in water, the player's square
                // just won't melt. He/she gets a little iceberg.
                if (agent != null && !(agent instanceof Player)) {
                    cell.removeAgent(agent);
                }
                if (cell.getAgent() == null) {
                    cell.setTerrain(ice.getTerrain());    
                }
            } else if (cell.getTerrain() instanceof Snow) {
                Snow snow = (Snow)cell.getTerrain();
                cell.setTerrain(snow.getTerrain());
            }
        }
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<Fire>() {
        public Fire create(String[] args) {
            return new Fire();
        }
    };

}
