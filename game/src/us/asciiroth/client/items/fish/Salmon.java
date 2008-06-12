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
package us.asciiroth.client.items.fish;

import static us.asciiroth.client.core.Color.SALMON;
import us.asciiroth.client.Registry;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;
import us.asciiroth.client.effects.Fire;
import us.asciiroth.client.terrain.FlatTerrain;
import us.asciiroth.client.terrain.LowImpassableTerrain;

/**
 * Salmon do nothing when eaten, but when they are thrown they act like grenades.
 * <p>
 * TODO: I don't know about this one... salmon might be changed before 1.0. 
 */
public class Salmon extends Fish {
    
    private final Fire fire;

    private Salmon() {
        super("Salmon", new Symbol("&prop;", SALMON));
        this.fire = (Fire)Registry.get().getPiece(Fire.class);
    }
    
    @Override
    public void onUse(Event event) {
        super.onUse(event);
    }
    
    // TODO: Mixin with a grenade..., 
    
    @Override
    public void onHit(Event event, Cell agentLoc, Agent agent) {
        Game.get().damage(agentLoc, agent, CombatStats.FIREBALL_DAMAGE);
    }
    @Override
    public void onThrowEnd(Event event, Cell cell) {
        event.cancel();
        // When the fireball hits the edge of the map, I'd prefer it
        // not spread fire everywhere, but I'm not sure how to do that.
        int len = Direction.getAdjacentDirections().size();
        for (int i=0; i < len; i++) {
            Direction dir = Direction.getAdjacentDirections().get(i);
            Cell adj = cell.getAdjacentCell(dir);
            if (adj != null) {
                // TODO: this terrain/apparent terrain stuff sure is going to be buggy.
                if (adj.getApparentTerrain() instanceof FlatTerrain || 
                    adj.getApparentTerrain() instanceof LowImpassableTerrain) {
                    adj.getEffects().add(this.fire);    
                }
            }
        }
        cell.getEffects().add(this.fire);
    }
    /** Type serializer. */
    public static final Serializer<Salmon> SERIALIZER = new TypeOnlySerializer<Salmon>() {
        public Salmon create(String[] args) {
            return new Salmon();
        }
        public String getTag() {
            return "Fish";
        }
    };
}
