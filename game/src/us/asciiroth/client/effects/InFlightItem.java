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

import static us.asciiroth.client.core.Flags.AMMUNITION;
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
import us.asciiroth.client.core.Piece;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.event.Events;

/**
 *  
 */
public class InFlightItem extends AbstractPiece implements Animated, Effect {

    private Item item;
    private Direction direction;
    private Piece originator;
    private int squares;
    
    /**
     * Constructor.
     * @param item
     * @param direction
     * @param squares
     */
    public InFlightItem(Item item, Direction direction, Piece originator, int squares) {
        super(item.getName(), 0, item.getSymbol());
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
    /**
     * The last piece that touches a flying item is essentially the originator: a 
     * piece that can't be hurt by the flying thing because it is its own 
     * ammunition.  
     * 
     * @return  the piece that last fired or touched the flying item, for pieces
     *          that change the flight path of the item.
     */
    public Piece getOriginator() {
        return originator;
    }
    public void setOriginator(Piece originator) {
        this.originator = originator;
    }
    public int getSquares() {
        return squares;
    }
    public void setSquares(int squares) {
        this.squares = squares;
    }
    public boolean isTransient() {
        return (item.is(AMMUNITION));
    }
    public boolean isAboveAgent() {
        return false;
    }
    @Override
    public Symbol getSymbol() {
        return item.getSymbol();
    }
    public boolean randomSeed() {
    	return false;
    }
    public void onTick(Context ctx, Cell cell, int tick) {
        if (tick <= squares) {
            inFlight(Game.get().createEvent(), cell);
        } else {
            endFlight(Game.get().createEvent(), cell);
        }
    }
    private void inFlight(Event e, Cell cell) {
        // Try to move to the next square, and then deal with the consequences.
        Cell next = cell.getAdjacentCell(direction);
        if (next != null) {
            // Some agents it makes sense for an item to fall next to them,
            // but it looks odd to me when you throw something like the hammer.
            // It's okay for now though.
            Agent agent = next.getAgent();
            if (agent != null) {
                Player player = e.getPlayer();
                // This is done first so the agent can basically determine if this is a 
                // hit or not (if it is, the event should be cancelled... although this)
                // will not stop the item's event, it will stop the flier.
                agent.onHitBy(e, next, item, direction);
                // Agent cannot hit self, and non-player agents cannot hit other non-players.
                if (originator != agent && (player == originator || player == agent)) {
                    // The item then typically determines what it means to be hit
                    item.onHit(e, next, agent);
                }
            } else {
                next.getTerrain().onFlyOver(e, next, this);
            }
        } else {
            e.cancel();
        }
        if (e.isCancelled()) {
            endFlight(e, cell);
        } else {
            cell.getEffects().moveEffectTo(next, this);
            if (originator == e.getPlayer()) {
                Events.get().fireClearCell(next);
            }
        }
    }
    
    protected void endFlight(Event e, Cell cell) {
        cell.getEffects().remove(this);
        Game.get().drop(e, cell, item);
    }
}
