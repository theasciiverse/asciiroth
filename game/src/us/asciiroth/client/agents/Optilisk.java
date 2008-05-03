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
import us.asciiroth.client.items.Parabullet;

/**
 * A beholder or floating eye, a la Nethack. It freezes the player just like the 
 * Nethack variant, but in a manner more in keeping with the arcade-like nature of
 * Asciiroth. These guys can be deadly. 
 *
 */
public class Optilisk extends AbstractAgent implements Agent, Animated {

    private static final Targeting shootTargeting = new Targeting()
        .setAttackPlayer(true)
        .setRange(10);
    private static final Targeting moveTargeting = new Targeting()
        .setRange(14)
        .setAttackPlayer(true)
        .setDoRandom(true)
        .setDoVisited(true);
    
    private final Parabullet bullet;
    
    /** Constructor. Public access so it can be used in example pieces. */
    public Optilisk() {
        this(Color.NONE);
    }
    
    /**
     * Constructor.
     * @param color
     */
    public Optilisk(Color color) {
        super("Optilisk", color, CombatStats.OPTILISK_CTBH, 
            new Symbol("e", Color.BLUE).setOutside(Color.DARKBLUE));
        this.bullet = (Parabullet)Registry.get().getPiece(Parabullet.class);
    }
    
    @Override
    public void onHitBy(Event event, Cell agentLoc, Agent agent) {
        event.cancel();
    }
    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent) {
        Game.get().damage(agentLoc, agent, CombatStats.OPTILISK_DAMAGE);
    }
    @Override
    public void onDie(Event event, Cell agentLoc) {
        event.getBoard().fireColorEvent(event, color);
    }
    public void onTick(Context ctx, Cell cell, int tick) {
        if (tick % 10 == 0) {
            Game.get().shootItem(cell, this, bullet, shootTargeting);
        } else if (tick % 5 == 0) {
            Game.get().agentMove(cell, this, moveTargeting);
        }
    }
    
    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<Optilisk>() {
        public Optilisk create(String[] args) {
            return new Optilisk((args.length == 2) ? Color.byName(args[1]) : Color.NONE);
        }
        public Optilisk example() {
            return new Optilisk();
        }
        public String store(Optilisk o) {
            return "Optilisk|"+o.color.getName();
        }
        public String template(String type) {
            return "Optilisk|{color?}";
        }
    };

}
