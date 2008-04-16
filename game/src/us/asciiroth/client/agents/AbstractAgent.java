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

import com.google.gwt.user.client.Random;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.AbstractPiece;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Symbol;

/**
 * Handles the whole health thing.
 *
 */
public abstract class AbstractAgent extends AbstractPiece implements Agent {

    private int health;
    
    /**
     * Constructor.
     * @param name
     * @param health
     * @param symbol
     */
    public AbstractAgent(String name, int health, Symbol symbol) {
        super(name, symbol);
        this.health = health;
    }
    /**
     * For agents, "health" is the chance of destroying an agent. The 
     * higher the number, the harder to kill.
     * 
     * 
     */
    public int damage(int delta) {
        if (delta == 0) {
            return health;
        }
        int test = this.health + delta;
        if (test <= 0) {
            test = 5;
        }
        return (Random.nextInt(100) > test) ? 0 : test;
    }
    public void onHit(Event event, Cell agentLoc, Agent agent) {
    }
    public void onTouchedBy(Event event, Cell agentLoc, Agent agent) {
    }
    public void onTouchedBy(Event event, Cell itemLoc, Item item) {
    }
}
