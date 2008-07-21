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

import static us.asciiroth.client.core.Color.CYAN;
import static us.asciiroth.client.core.Color.DARKSEAGREEN;
import static us.asciiroth.client.core.Color.GREENYELLOW;
import static us.asciiroth.client.core.Flags.FIRE_RESISTANT;
import static us.asciiroth.client.core.Flags.PARALYSIS_RESISTANT;
import static us.asciiroth.client.core.Flags.STONING_RESISTANT;
import us.asciiroth.client.Registry;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.items.Arrow;
import us.asciiroth.client.items.Bullet;
import us.asciiroth.client.items.Fireball;
import us.asciiroth.client.items.Parabullet;
import us.asciiroth.client.items.PoisonDart;

import com.google.gwt.user.client.Random;

/**
 * Supposed to be a boss agent, but really it's boring... just more of
 * the same, and with Terminus Est, quite easily defeated. Needs work.
 */
public class Asciiroth extends AbstractAnimatedAgent {

    private static final Targeting firing = new Targeting()
        .attackPlayer(20);

    private static final Targeting targeting = new Targeting()
        .attackPlayer(25)
        .dodgeBullets(100)
        .keepDistance(4)
        .trackPlayer()
        .moveRandomly();
    
    private static final Symbol[] SYMBOLS = {
        new Symbol("&alefsym;", CYAN),
        new Symbol("&alefsym;", DARKSEAGREEN),
        new Symbol("&alefsym;", GREENYELLOW)
    };
    
    public Asciiroth(Color color) {
        super("Asciiroth", (PARALYSIS_RESISTANT | STONING_RESISTANT | FIRE_RESISTANT), 
            color, CombatStats.ASCIIROTH_CTBH, SYMBOLS[0]);
    }
    public void onTick(Context ctx, Cell cell, int tick) {
        if (tick % 3 == 0) {
            Game.get().agentMove(cell, this, targeting);            
        } else if (tick % 8 == 0){
            Game.get().shoot(cell, this, getAmmo(), firing);
        } else {
            Events.get().fireRerender(cell, this, SYMBOLS[tick%3]);
        }
    }
    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent, Direction dir) {
        Game.get().damage(agentLoc, agent, CombatStats.ASCIIROTH_DAMAGE);
    }
    @Override
    public void onDie(Event event, Cell cell) {
        super.onDie(event, cell);
    }
    private Item getAmmo() {
        switch(Random.nextInt(5)) {
        case 0:
            return (Item)Registry.get().getPiece(Bullet.class);
        case 1:
            return (Item)Registry.get().getPiece(PoisonDart.class);
        case 2:
            return (Item)Registry.get().getPiece(Fireball.class);
        case 3:
            return (Item)Registry.get().getPiece(Arrow.class);
        case 4:
            return (Item)Registry.get().getPiece(Parabullet.class);
        }
        return null;
    }
    
    public static final Serializer<Asciiroth> SERIALIZER = new BaseSerializer<Asciiroth>() {
        public Asciiroth create(String[] args) {
            return new Asciiroth(Color.byName(args[1]));
        }
        public Asciiroth example() {
            return new Asciiroth(Color.NONE);
        }
        public String getTag() {
            return "Agents";
        }
        public String store(Asciiroth a) {
            return "Asciiroth|"+a.color.getName();
        }
        public String template(String type) {
            return "Asciiroth|{color}";
        }
    };
}
