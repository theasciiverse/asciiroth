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
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.items.Fireball;

/**
 * A beholder or floating eye, a la Nethack. It freezes the player just like the 
 * Nethack variant, but in a manner more in keeping with the arcade-like nature of
 * Asciiroth. These guys can be deadly. 
 *
 */
public class Thermadon extends AbstractAgent implements Agent, Animated {

    private static final Targeting shootTargeting = new Targeting()
        .setAttackPlayer(true)
        .setRange(6);
    private static final Targeting moveTargeting = new Targeting()
        .setRange(14)
        .setAttackPlayer(true)
        .setDoRandom(true)
        .setDoVisited(true);
    
    private final Fireball bullet;
    
    /** Constructor. Public access so it can be used in example pieces. */
    public Thermadon() {
        this(Color.NONE);
    }
    /**
     * Constructor.
     * @param color
     */
    public Thermadon(Color color) {
        super("Thermadon", color, CombatStats.THERMADON_CTBH, new Symbol("&ETH;", Color.FIREBRICK));
        this.bullet = (Fireball)Registry.get().getPiece(Fireball.class);
    }
    
    @Override
    public void onHitBy(Event event, Cell agentLoc, Agent agent) {
        event.cancel();
    }
    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent) {
        Game.get().damage(agentLoc, agent, CombatStats.THERMADON_DAMAGE);
    }
    @Override
    public void onDie(Event event, Cell agentLoc) {
        event.getBoard().fireColorEvent(event, color);
    }
    public void onTick(Context ctx, Cell cell, int tick) {
        if (tick % 15 == 0) {
            Game.get().shootItem(cell, this, bullet, shootTargeting);
        } else if (tick % 7 == 0) {
            Game.get().agentMove(cell, this, moveTargeting);
        }
    }
    
    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<Thermadon>() {
        public Thermadon create(String[] args) {
            return new Thermadon((args.length == 2) ? Color.byName(args[1]) : Color.NONE);
        }
        public Thermadon example() {
            return new Thermadon();
        }
        public String store(Thermadon t) {
            return "Thermadon|"+t.color.getName();
        }
        public String template(String type) {
            return "Thermadon|{color?}";
        }
    };
}
