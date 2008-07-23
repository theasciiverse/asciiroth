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
package us.asciiroth.client.agents.npc;

import us.asciiroth.client.Registry;
import us.asciiroth.client.agents.Targeting;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.State;
import us.asciiroth.client.items.Arrow;

public class Archer extends NPC {
    
    private static final Targeting WANDER_TARGETING = 
        new Targeting().moveRandomly();
    private static final Targeting ATTACK_TARGETING = 
        new Targeting().moveRandomly().attackPlayer(10).trackPlayer().keepDistance(4);
    private static final Targeting FIRE_TARGETING = 
        new Targeting().attackPlayer(10);
    
    private final Arrow arrow;
    
    /**
     * Constructor.
     * @param state
     * @param message
     */
    public Archer(State state, String message) {
        this(state, message, null, null, null, null);
    }
    /**
     * Constructor.
     * @param state
     * @param message
     * @param questColor
     * @param doneColor
     * @param inQuestMsg
     * @param flag
     */
    public Archer(State state, String message, Color questColor, Color doneColor, String inQuestMsg, String flag) {
        this("Archer", state, message, questColor, doneColor, inQuestMsg, flag, 
            CombatStats.ARCHER_CTBH, CombatStats.ARCHER_DAMAGE, "&Aacute;");
    }
    
    protected Archer(String name, State state, String message, Color questColor, 
        Color doneColor, String inQuestMsg, String flag, int chanceToHit, int damage, String symbol) {
        super(name, state, message, questColor, doneColor, inQuestMsg, flag, chanceToHit, damage, symbol);
        this.arrow = (Arrow)Registry.get().getPiece(Arrow.class);
    }
    
    @Override
    protected void friendlyTick(Context ctx, Cell cell, int tick) {
        if (tick % 10 == 0) {
            Game.get().agentMove(cell, this, WANDER_TARGETING);
        }
    }
    @Override
    protected void hostileTick(Context ctx, Cell cell, int tick) {
        if (tick % 4 == 0) {
            Game.get().agentMove(cell, this, ATTACK_TARGETING);
        }
        if (tick % 5 == 0) {
            Game.get().shoot(cell, this, arrow, FIRE_TARGETING);
        }
    }
    /** Type serializer. */
    public static final Serializer<? extends NPC> SERIALIZER = new NPCSerializer<Archer>() {
        public Archer create(String[] args) {
            return (args.length == 7) ?
                new Archer(State.byName(args[1]), args[2], Color.byName(args[3]), Color.byName(args[4]), args[5], args[6]) :
                new Archer(State.byName(args[1]), args[2]);
        }
        public Archer example() {
            return new Archer(State.OFF, "I am a test");
        }
    };
}
