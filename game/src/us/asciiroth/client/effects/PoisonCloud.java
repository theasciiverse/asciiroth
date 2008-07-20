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
package us.asciiroth.client.effects;

import static us.asciiroth.client.core.Color.NONE;
import static us.asciiroth.client.core.Color.PURPLE;
import static us.asciiroth.client.core.Flags.PLAYER;
import static us.asciiroth.client.core.Flags.POISONED;
import static us.asciiroth.client.core.Flags.POISON_RESISTANT;
import us.asciiroth.client.agents.AgentUtils;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.AbstractPiece;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Effect;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.util.Util;

/**
 * A cloud of poison, if the player is within it, it's very, very
 * likely he or she will become poisoned. 
 *
 */
public class PoisonCloud extends AbstractPiece implements Animated, Effect {

    private Symbol currentSymbol;
    
    private PoisonCloud() {
        super("Poison Cloud", 0, new Symbol("&#160;", NONE, PURPLE));
    }
    public boolean isTransient() {
        return true;
    }
    public boolean isAboveAgent() {
        return false;
    }
    public boolean randomSeed() {
    	return false;
    }
    public void onTick(Context ctx, Cell cell, int tick) {
        boolean outside = ctx.getBoard().isOutside();
        Color bg = cell.getTerrain().getSymbol().getBackground(outside);
        Color newBg = Util.oscillate(bg, symbol.getBackground(outside), 5, tick);
        
        Agent agent = cell.getAgent();
        if (tick < 5) {
            this.currentSymbol = new Symbol(symbol.getEntity(), NONE, newBg);
            Events.get().fireRerender(cell, this, currentSymbol);            
            if (agent != null && agent.is(PLAYER)) {
                Player player = ctx.getPlayer();
                if (!AgentUtils.testResistance(player, POISON_RESISTANT)) {
                    player.add(POISONED);
                }
            }
        } else {
            cell.getEffects().remove(this);
        }
    }
    /** Type serializer. */
    public static final Serializer<PoisonCloud> SERIALIZER = new TypeOnlySerializer<PoisonCloud>() {
        public PoisonCloud create(String[] args) {
            return new PoisonCloud();
        }
        public String getTag() {
            return "Ammunition";
        }
    };

}
