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
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.terrain.LavaBase;
import us.asciiroth.client.ui.Log;

/**
 * An agent that lives and fights in lava (it should not be placed outside
 * of lava, or it won't be able to move).
 *
 */
public class LavaWorm extends AbstractAgent implements Animated {
    
    private static final Targeting targeting = new Targeting()
        .setAttackPlayer(true)
        .setDoRandom(true)
        .setDoVisited(true)
        .setRange(8);
    
    private final Color color;

    /** Constructor. */
    public LavaWorm() {
        this(Color.NONE);
    }
    /**
     * Constructor
     * @param color     color of event fired when this agent dies
     */
    public LavaWorm(Color color) {
        super("Lava Worm", CombatStats.LAVA_WORM_CTH, new Symbol("&pound;", Color.RED));
        this.color = color;
    }
    @Override
    public boolean canEnter(Terrain terrain, Direction direction, Cell from, Cell to) {
        return (terrain instanceof LavaBase); // only moves in Lava.
    }
    @Override
    public void onHitBy(Event event, Cell agentLoc, Agent agent) {
        event.cancel();
    }
    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent) {
        Game.get().damage(agentLoc, agent, CombatStats.LAVA_WORM_DAMAGE);
    }
    @Override
    public void onDie(Event event, Cell agentLoc) {
        event.getBoard().trigger(color);
    }
    public void onTick(Cell cell, int tick) {
        if (tick % 3 == 0) {
            Game.get().agentMove(cell, this, targeting);
        }
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<LavaWorm>() {
        public LavaWorm create(String[] args) {
            return (args.length == 2) ? new LavaWorm(Color.byName(args[1])) : new LavaWorm();
        }
        public LavaWorm example() {
            return new LavaWorm();
        }
        public String store(LavaWorm piece) {
            return "LavaWorm|"+piece.color.getName();
        }
        public String template(String type) {
            return "LavaWorm|{color?}";
        }
    };
}
