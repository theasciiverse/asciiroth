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
package us.asciiroth.client.core;

import java.util.HashMap;
import java.util.Map;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.items.MirrorShield;
import us.asciiroth.client.items.Parabullet;
import us.asciiroth.client.items.Stoneray;
import us.asciiroth.client.ui.InputManager;
import us.asciiroth.client.util.Util;

/**
 * This represents both the player, and the state of the game for the 
 * player. Not to be confused with the Game object which is the primary
 * controller component for the game.
 *  
 */
public class Player implements Agent, Animated {
    public static final int MAX_HEALTH = 255;
    
    private String name;
    private InputManager inputManager;
    private Map<String, String> unsavedMaps;
    private PlayerBag bag;
    private Flags flags;
    private int health;
    private String scenarioURL;
    private String boardID;
	private int startX;
	private int startY;
    private int damageCountDown;
    private int healCountDown;
    
    private PlayerSymbol symbol;
	
	public Player(InputManager inputManager) {
        this.inputManager = inputManager;
        this.bag = new PlayerBag();
        this.flags = new Flags();
        this.health = MAX_HEALTH;
        this.unsavedMaps = new HashMap<String, String>();
        this.symbol = new PlayerSymbol();
	}
    
    // The player as game state store
    
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public Color getColor() {
        return Color.NONE;
    }
    public String getBoardID() {
        return boardID;
    }
    public void setBoardID(String url) {
        this.boardID = url;
    }
    public String getScenarioURL() {
        return (scenarioURL == null) ? "" : scenarioURL;
    }
    public void setScenarioURL(String base) {
        this.scenarioURL = base;
    }
    public Map<String, String> getUnsavedMaps() {
        return unsavedMaps;
    }
    public void setUnsavedMaps(Map<String, String> unsavedMaps) {
        this.unsavedMaps = unsavedMaps;
    }
    public PlayerBag getBag() {
        return bag;
    }
    public Flags getFlags() {
        return flags;
    }
    public void setHealth(int health) {
        this.health = health;
        Events.get().firePlayerChanged(this);
    }
    public int changeHealth(int delta) {
        if (delta == 0) {
            return health;
        }
        // The game uses positive numbers for the changeHealth delta,
        // these are treated as percentage chances to kill all agents
        // except the player, where we just subtract the delta.
        int old = health;
        health = Util.inRange(health-delta, 0, MAX_HEALTH);
        if (health < old) {
            damageCountDown = 2;
        } else if (old < health) {
            healCountDown = 2;
        }
        // Well...
        Events.get().fireCellChanged(Game.get().getBoard().getCurrentCell());
        Events.get().firePlayerChanged(this);
        if (health <= 0) {
            Game.get().gameOver(null);
        }
        return health;
    }
    public int getStartX() {
        return startX;
    }
    public int getStartY() {
        return startY;
    }
    public void setStartXY(int x, int y) {
        this.startX = x;
        this.startY = y;
    }
    
    // Agent
    public Symbol getSymbol() {
        return symbol;
        /*
        boolean outside = Game.get().getBoard().isOutside();
        Color healthColor = (outside) ? 
                new Color(MAX_HEALTH-health, 0, 0) : new Color(MAX_HEALTH, health, health);
        if (healCountDown > 0) {
            return new Symbol("@", healthColor, Color.GREEN);
            // return new Symbol("&#x263B;", healthColor, Color.GREEN);
        }
        if (damageCountDown > 0) {
            return new Symbol("@", healthColor, Color.RED);
        }
        return new Symbol("@", healthColor);
        */
    }
    public boolean canEnter(Terrain terrain, Direction direction, Cell from, Cell to) {
        return true;
    }
    public void onHit(Event event, Cell agentLoc, Agent agent, Direction dir) {
        Item item = getBag().getSelected();
        item.onHit(event, agentLoc, agent);
    }
    public void onHitBy(Event event, Cell agentLoc, Agent agent, Direction dir) {
        event.cancel();
    }
    public void onHitBy(Event event, Cell itemLoc, Item item, Direction dir) {
        Item selected = getBag().getSelected();
        if ((item instanceof Parabullet || item instanceof Stoneray) && selected instanceof MirrorShield) {
            Game.get().shootItem(event, itemLoc, this, item, dir.getReverseDirection());
            // Cancel event after shooting or else shooting doesn't work because
            // of the cancelled event.
            event.cancel(); 
        }
    }
    public void onDie(Event event, Cell agentLoc) {
        // TODO: game over should be called from here.
    }

    // Animated
    public void onTick(Context ctx, Cell cell, int tick) {
        if (damageCountDown > 0) {
            damageCountDown--;
            if (damageCountDown == 0) {
                Events.get().fireRerender(cell, this, getSymbol());
            }
        }
        if (healCountDown > 0) {
            healCountDown--;
            if (healCountDown == 0) {
                Events.get().fireRerender(cell, this, getSymbol());
            }
        }
        inputManager.processNextAction();
    }
    
    private class PlayerSymbol extends Symbol {
        private PlayerSymbol() {
            super("@", Color.WHITE);
        }
        @Override
        public Color getColor(boolean outside) {
            return (outside) ? 
                new Color(MAX_HEALTH-health, 0, 0) : new Color(MAX_HEALTH, health, health);
        }
        @Override
        public Color getBackground(boolean outside) {
            if (healCountDown > 0) {
                return Color.GREEN;
            } else if (damageCountDown > 0) {
                return Color.RED;
            }
            return null;
        }
        @Override
        public String getEntity() {
            return "@";
        }
        /*
        
        boolean outside = Game.get().getBoard().isOutside();
        Color healthColor = (outside) ? 
                new Color(MAX_HEALTH-health, 0, 0) : new Color(MAX_HEALTH, health, health);
        if (healCountDown > 0) {
            return new Symbol("@", healthColor, Color.GREEN);
            // return new Symbol("&#x263B;", healthColor, Color.GREEN);
        }
        if (damageCountDown > 0) {
            return new Symbol("@", healthColor, Color.RED);
        }
        return new Symbol("@", healthColor);
         */
    }

}
