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
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.ColorListener;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.items.Rock;
import us.asciiroth.client.util.Util;

/**
 * A statue. Statues represent an agent, and in fact, can be turned
 * into that agent on a color event. Statues can also be smashed 
 * apart with a big hammer... I wonder about that. Might remove it.
 *
 */
public class Statue extends StandIn implements ColorListener {

    private final Color color;
    private final String name;
    private final Symbol symbol;
    
    /**
     * Constructor.
     * @param agent
     * @param color
     */
    public Statue(Agent agent, Color color) {
        super(agent);
        this.color = color;
        this.name = agent.getName() + " Statue";
        this.symbol = new Symbol(agent.getSymbol().getEntity(), Color.LESSNEARBLACK).setOutside(Color.BUILDING_WALL);
    }
    public boolean isTransient() {
        return false;
    }
    @Override
    public int changeHealth(int value) {
        return 100;
    }
    @Override
    public Color getColor() {
        return color;
    }
    @Override
    public String getName() {
        return name;
    }
    @Override
    public Symbol getSymbol() {
        return symbol;
    }
    @Override
    public void onHitBy(Event event, Cell agentLoc, Agent agent) {
        event.cancel();
        /* This is neat but it just makes the game too easy. 
        Player player = (Player)agent;
        Item item = player.getBag().getSelected();
        if (item instanceof BigHammer) {
            event.addMessage(agentLoc, "The statue smashes into little itty bitty rocks...");
            agentLoc.removeAgent(this);
            for (int i=0; i < 3; i++) {
                agentLoc.getBag().add((Rock)Registry.get().getPiece(Rock.class));    
            }
        }
        */
    }
    @Override
    public void onTick(Context ctx, Cell cell, int tick) {
        // It's a statue... 
    }
    /**
     * On a color trigger, the statue turns into the agent it represents.
     */
    public void onColorEvent(Context ctx, Cell cell) {
        cell.setAgent(agent);
    }
    
    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<Statue>() {
        public Statue create(String[] args) {
            return new Statue(unescAgent(args[1]), Color.byName(args[2]));
        }
        public Statue example() {
            return new Statue(new Triffid(Color.NONE), Color.NONE);
        }
        public String store(Statue s) {
            return Util.format("Statue|{0}|{1}", esc(s.agent), s.color.getName());
        }
        public String template(String type) {
            return "Statue|{agent}|{color}";
        }
    };
}
