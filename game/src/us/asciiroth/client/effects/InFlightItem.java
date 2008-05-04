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
package us.asciiroth.client.effects;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.AbstractPiece;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Effect;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.items.Ammunition;

/**
 *  
 */
public class InFlightItem extends AbstractPiece implements Animated, Effect {

    private Item item;
    private Direction direction;
    private Agent originator;
    private int squares;
    
    /**
     * Constructor.
     * @param item
     * @param direction
     * @param squares
     */
    public InFlightItem(Item item, Direction direction, Agent originator, int squares) {
        super(item.getName(), item.getSymbol());
        this.item = item;
        this.direction = direction;
        this.originator = originator;
        this.squares = squares;
    }
    public Item getItem() {
        return item;
    }
    public void setItem(Item item) {
        this.item = item;
    }
    public Direction getDirection() {
        return direction;
    }
    public void setDirection(Direction direction) {
        this.direction = direction;
    }
    public Agent getOriginator() {
        return originator;
    }
    public boolean isTransient() {
        return (item instanceof Ammunition);
    }
    @Override
    public Symbol getSymbol() {
        return item.getSymbol();
    }
    public void onTick(Context ctx, Cell cell, int tick) {
        if (tick <= squares) {
            inFlight(Game.get().createEvent(direction, false), cell);    
        } else {
            endFlight(Game.get().createEvent(direction, false), cell);
        }
    }
    private void inFlight(Event event, Cell cell) {
        // Try to move to the next square, and then deal with the consequences.
        Cell next = cell.getAdjacentCell(event.getDirection());
        if (next != null) {
            // Some agents it makes sense for an item to fall next to them,
            // but it looks odd to me when you throw something like the hammer.
            // It's okay for now though.
            Agent agent = next.getAgent();
            if (agent != null) {
                Player player = event.getPlayer();
                // Agent cannot hit self, and non-player agents cannot hit other non-players.
                if (originator != agent && (player == originator || player == agent)) {
                    agent.onHitBy(event, next, item);
                    if (!event.isCancelled()) {
                        item.onHit(event, next, agent);    
                    }
                }
                event.cancel();
            } else {
                next.getTerrain().onFlyOver(event, next, this);    
            }
        } else {
            event.cancel();
        }
        if (event.isCancelled()) {
            endFlight(event, cell);
            /*
            cell.getEffects().remove(this);
            // TODO: item.onFall() is similar to Ammunition... but Ammunition is 
            // important as a marker interface as it's how we determine a piece is
            // transient and shouldn't be saved on the board.
            if (isTransient()) {
                item.onThrowEnd(event, cell);
            } else {
                // Clear cancel and test if the terrain allows a drop here, finally,
                // execute the item's onFall (which can also cause the item to disappear.
                // This gets into ammunition territory.
                event.suppressCancel();
                cell.getTerrain().onDrop(event, cell, item);
                if (!event.isCancelled()) {
                    item.onThrowEnd(event, cell);
                    // Ammunition lands on the ground.
                    if (!event.isCancelled()) {
                        cell.getBag().add(item);
                    }
                }
            }
            */
        } else {
            cell.getEffects().moveEffectTo(next, this);
        }
    }
    
    protected void endFlight(Event event, Cell cell) {
        cell.getEffects().remove(this);
        // TODO: item.onFall() is similar to Ammunition... but Ammunition is 
        // important as a marker interface as it's how we determine a piece is
        // transient and shouldn't be saved on the board.
        Game.get().drop(event, cell, item);
        /*
        if (isTransient()) {
            item.onThrowEnd(event, cell);
        } else {
            // Clear cancel and test if the terrain allows a drop here, finally,
            // execute the item's onFall (which can also cause the item to disappear.
            // This gets into ammunition territory.
            event.suppressCancel();
            cell.getTerrain().onDrop(event, cell, item);
            if (!event.isCancelled()) {
                item.onThrowEnd(event, cell);
                // Ammunition lands on the ground.
                if (!event.isCancelled()) {
                    cell.getBag().add(item);
                }
            }
        }
        */
    }
}
