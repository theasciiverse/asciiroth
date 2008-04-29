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
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Flags;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;
import us.asciiroth.client.terrain.TerrainUtils;
import us.asciiroth.client.terrain.compound.ParalysisCell;
import us.asciiroth.client.terrain.compound.StandIn;

import com.google.gwt.user.client.Random;

/**
 * A bullet that will paralyze an agent when hit, if the agent isn't resistant
 * to paralysis. The player can gain this ability, but it has a chance of being
 * lost every time the player is shot like this.
 */
public class Parabullet extends AbstractItem implements Ammunition {

    private static final Symbol[] SYMBOLS = new Symbol[] {
        new Symbol("&#8901;", Color.DARKVIOLET),
        new Symbol("&#183;", Color.DARKVIOLET),
        new Symbol("&#8226;", Color.DARKVIOLET)
    };
    
    /** Constructor. */
    Parabullet() {
        super("Paralysis Bullet", SYMBOLS[0]);
    }
    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent) {
        Player player = event.getPlayer();
        if (agent == player) {
            if (player.getFlags().is(Flags.PARALYSIS_RESISTANT)) {
                if (Random.nextInt(100) < 20) {
                    event.getPlayer().getFlags().remove(Flags.PARALYSIS_RESISTANT);
                }
                return;
            }
        }
        // TODO: Yeah, this is scary. Do we have to keep track of all the compound 
        // terrain types we might not want to end up endlessly nested?!? We do persist
        // this...
        if (!(agentLoc.getTerrain() instanceof StandIn)) {
            ParalysisCell pc = (ParalysisCell)Registry.get().getPiece(ParalysisCell.class);
            StandIn standIn = TerrainUtils.getStandInTerrain(agentLoc, pc, 40);
            agentLoc.setTerrain(standIn);
        }
    }
    @Override
    public Symbol getSymbol() {
        return SYMBOLS[Random.nextInt(3)];
    }

    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<Parabullet>() {
        public Parabullet create(String[] args) {
            return new Parabullet();
        }
    };
}
