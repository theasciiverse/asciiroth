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
package us.asciiroth.client.terrain;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.HasColor;
import us.asciiroth.client.core.Piece;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.State;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.effects.InFlightItem;
import us.asciiroth.client.util.Util;

/**
 * A switch. If the player "touches" it, it will fire a color event
 * on the board, matching the switch's color.
 *
 */
public class Switch extends Impassable implements HasColor {

    private final Color color;
    private final State state;
    
    /**
     * Constructor.
     * @param color
     * @param state
     */
    private Switch(Color color, State state) {
        super("Switch", (state.isOn()) ?
            new Symbol("!", Color.BLACK, color) :
            (state.isOff()) ? new Symbol("&#161;", Color.BLACK, color) :
            null
        );
        this.color = color;
        this.state = state;
    }
    public Color getColor() {
        return color;
    }
    /**
     * Get the state of this switch. On/off doesn't really matter so much 
     * here as that every activation of the switch causes it to change
     * appearance and fire a color event.
     * @return  the trigger state (on or off)
     */
    public State getState() {
        return state;
    }
    @Override
    public void onEnter(Event event, Agent agent, Cell from, Cell to) {
        super.onEnter(event, agent, from, to);
        if (event.getDirection().isDiagonal()) {
            event.addMessage(to, "You must use it square on");
            return;
        }
        TerrainUtils.toggleCellState(to, state);
        event.getBoard().trigger(color);
    }
    /**
     * You can throw things at switches and trigger them, but you can't shoot
     * at them.
     * @param event
     * @param cell
     * @param flier 
     */
    @Override
    public void onFlyOver(Event event, Cell cell, InFlightItem flier) {
        super.onFlyOver(event, cell, flier);
        if (!flier.isTransient()) {
            TerrainUtils.toggleCellState(cell, state);
            event.getBoard().trigger(color);
        }
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new Serializer() {
        public Piece create(String[] args) {
            return new Switch(Color.byName(args[1]), State.byName(args[2]));
        }
        public String store(Piece piece) {
            Switch s = (Switch)piece;
            return Util.format("Switch|{0}|{1}", s.color.getName(), s.state.getName());
        }
        public Piece example() {
            return new Switch(Color.STEELBLUE, State.ON);
        }
        public String template(String key) {
            return "Switch|{color}|{state}";
        }
    };
}
