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

import us.asciiroth.client.board.Board;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.event.Events;

/**
 * A game event, with the information necessary for the callbacks on the various 
 * pieces to create a meaningful response to the event.
 *
 */
public class Event extends Context {

    /**
     * Not every event involves a direction, but so many do that it is baked into 
     * the event class. 
     */
    private Direction direction;
    private boolean cancelled;
    private boolean forPlayer;
    
    /**
     * 
     * @param player
     * @param board
     * @param direction
     * @param forPlayer     Is this event for a player-initiated event? Only this kind
     *                      of event will record messages for display to the player; 
     *                      events for other agents just occur without messaging
     */
    public Event(Player player, Board board, Direction direction, boolean forPlayer) {
        super(player, board);
        this.direction = direction;
        this.forPlayer = forPlayer;
    }
    /**
     * Get the direction invovled in this event, if any.
     * @return  the direction of the current event (or null if there is no direction).
     */
    public Direction getDirection() {
        return direction;
    }
    /**
     * Set a new direction.
     * @param direction
     */
    public void setDirection(Direction direction) {
        this.direction = direction;
    }
    /**
     * Cancel this event. Usually this means the originally intended action is prevented,
     * but it can mean in certain circumstances that the normal flow of the event is 
     * changed. See the documentation for individual callback methods for details on what
     * will happen if the event is cancelled in the handling of that callback.
     *
     */
    public void cancel() {
        cancelled = true;
    }
    /**
     * Cancel this event and provide an explanation to the player, pointing to the current
     * cell where the player is.
     * @param message   a message to display to the player
     */
    public void cancel(String message) {
        cancelled = true;
        Events.get().fireMessage(getBoard().getCurrentCell(), message);
    }
    /**
     * Cancel this event and provide an explanation to the player, pointing to the indicated
     * cell. Note that currently, messages will only be shown on the two cells that are at 
     * either end of a directional event... were you to point somewhere else on the board, 
     * the message will not be displayed to the user.
     * @param cell      the cell that is the locus of the message
     * @param message   a message to display to the player
     */
    public void cancel(Cell cell, String message) {
        cancelled = true;
        Events.get().fireMessage(cell, message);
    }
    /**
     * Is the event cancelled?
     * @return      true if the event has been cancelled
     */
    public boolean isCancelled() {
        return cancelled;
    }
    /**
     * In the course of firing events it may be that one failure requires 
     * a further test. You can suppress cancel and test again. This really 
     * shouldn't be done outside of the Game singleton's controller methods, 
     * where event callbacks to the pieces are orchestrated.
     */
    public void suppressCancel() {
        cancelled = false;
    }
    // TODO: DOES NOT WORK. Or rather it does, but if the event is not cancelled, 
    // "current" and "target" are adjusted for the successful move, then the 
    // messages for this event are displayed, and at that time, the original 
    // "current" doesn't point to one of the two squares where a message would be 
    // shown. The to/target cell will work, so the message method below with the
    // correct cell is okay. Not sure what, if anything we want to do about this.
    // If moving the player is the only case of this, show messages then? 
    /*
    public void addMessage(String message) {
        Cell cell = board.getCurrentCell();
        addMessage(cell, message);
    }
    */
    /**
     * Add a message, with the indicated cell as the target of the message, but 
     * do not cancel the event. Allow the original action to occur successfully.
     * @param cell      the cell that is the locus of the message
     * @param message   a message to display to the player
     */
    public void addMessage(Cell cell, String message) {
        if (forPlayer) {
            Events.get().fireMessage(cell, message);
        }
    }
    /**
     * Add a message, with the indicated cell as the target of the message, that
     * should stay until the user dismisses the message.
     * @param message
     */
    public void addModalMessage(String message) {
        if (forPlayer) {
            Events.get().fireModalMessage(message);
        }
    }
}
