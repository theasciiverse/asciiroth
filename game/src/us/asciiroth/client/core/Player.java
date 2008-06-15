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

import static us.asciiroth.client.core.Color.GREEN;
import static us.asciiroth.client.core.Color.RED;
import static us.asciiroth.client.core.Color.WHITE;
import static us.asciiroth.client.experimental.Attributes.NOT_EDITABLE;
import static us.asciiroth.client.experimental.Attributes.ORGANIC;
import static us.asciiroth.client.experimental.Attributes.PLAYER;
import static us.asciiroth.client.experimental.Attributes.TERRESTRIAL;

import java.util.HashMap;
import java.util.Map;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.items.MirrorShield;
import us.asciiroth.client.items.Parabullet;
import us.asciiroth.client.items.Stoneray;
import us.asciiroth.client.ui.InputManager;
import us.asciiroth.client.ui.Log;
import us.asciiroth.client.util.Util;

/**
 * This represents both the player, and the state of the game for the 
 * player. Not to be confused with the Game object which is the primary
 * controller component for the game.
 *  
 */
public class Player implements Agent, Animated {
    public static final int MAX_HEALTH = 255;
    public static final int THROW_DISTANCE = 10;

    private String name;
    private InputManager inputManager;
    private Map<String, String> unsavedMaps;
    private PlayerBag bag;
    private int health;
    private String scenarioURL;
    private String boardID;
	private int startX;
	private int startY;
    private int damageCountDown;
    private int healCountDown;
    private long attributes;
    
    private PlayerSymbol symbol;
    
	public Player(InputManager im, String name, String scenarioURL, String boardID, int x, int y) {
		this.inputManager = im;
        this.bag = new PlayerBag();
        this.health = MAX_HEALTH;
        this.unsavedMaps = new HashMap<String, String>();
        this.symbol = new PlayerSymbol();
        this.name = name;
        this.scenarioURL = scenarioURL;
        this.boardID = boardID;
        this.startX = x;
        this.startY = y;
        this.attributes = (TERRESTRIAL | NOT_EDITABLE | ORGANIC | PLAYER);
        
        // For IM to update key status
        Events.get().fireFlagsChanged(attributes);
	}
    // The player as game state store
    public boolean is(long attribute) {
        return (attributes & attribute) == attribute;
    }
    public boolean not(long attribute) {
        return (attributes & attribute) != attribute;
    }
    public void add(long attribute) { 
        attributes |= attribute;
        Events.get().fireFlagsChanged(attributes);
    }
    public void remove(long attribute) { 
        attributes &= ~attribute; 
        Events.get().fireFlagsChanged(attributes);
    }
    public long flags() {
        return attributes;
    }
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
        	Game.get().gameOver("dead.html", false);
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
    }
    public boolean canEnter(Direction direction, Cell from, Cell to) {
        return true;
    }
    public void onHit(Event event, Cell agentLoc, Agent agent, Direction dir) {
        Item item = getBag().getSelected();
        item.onHit(event, agentLoc, agent);
    }
    public void onHitBy(Event event, Cell agentLoc, Agent agent, Direction dir) {
        event.cancel();
    }
    public void onDie(Event event, Cell agentLoc) {
    }
    public void onHitBy(Event event, Cell itemLoc, Item item, Direction dir) {
        Item selected = getBag().getSelected();
        // NOTE: here I think instanceof is appropriate because we're looking for very 
        // specific things, not capabilities.
        if ((item instanceof Parabullet || item instanceof Stoneray) && selected instanceof MirrorShield) {
            Game.get().shoot(event, itemLoc, this, item, dir.getReverseDirection());
        }
        // Cancel event after shooting or else shooting itself is canceled
        event.cancel(); 
    }

    // Animated
    public boolean randomSeed() {
    	return false;
    }
    public void onTick(Context ctx, Cell cell, int tick) {
        // While damage count down is positive, decrement and then at zero, re-render
        if (damageCountDown > 0 && --damageCountDown == 0) {
            Events.get().fireRerender(cell, this, getSymbol());
        }
        if (healCountDown > 0 && --healCountDown == 0) {
            Events.get().fireRerender(cell, this, getSymbol());
        }
        inputManager.processNextAction();
    }
    
    private class PlayerSymbol extends Symbol {
        private PlayerSymbol() {
            super("@", WHITE);
        }
        @Override
        public Color getColor(boolean outside) {
            return (outside) ? 
                new Color(MAX_HEALTH-health, 0, 0) : new Color(MAX_HEALTH, health, health);
        }
        @Override
        public Color getBackground(boolean outside) {
            if (healCountDown > 0) {
                return GREEN;
            } else if (damageCountDown > 0) {
                return RED;
            }
            return null;
        }
    }
    
    /**
     * Type serializer. We do not store player information as part of the board, but AgentProxies,
     * if they wrap the player, can involve the player in the board serialization. 
     *
     */
    public static Serializer<Player> SERIALIZER = new TypeOnlySerializer<Player>() {
		public Player create(String[] args) {
		    Log.get().debug("Player is being serialized");
			return Game.get().getPlayer();
		}
		@Override
		public Player example() {
			return new Player(null, "", "", "", -1, -1);
		}
		public String getTag() {return "";}
    };
    
}
