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
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Piece;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.State;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.items.Key;
import us.asciiroth.client.util.Util;

/**
 * A kind of switch that can only be flipped through the use of 
 * a key that matches the <code>KeySwitch</code>'s color.
 */
public class KeySwitch extends Impassable implements HasColor {
    
    private final Color color;
    private final State state;
    
    /**
     * Constructor.
     * @param color
     * @param state
     */
    private KeySwitch(Color color, State state) {
        super("Switch", (state.isOn()) ?
            new Symbol("?", Color.BLACK, color) :
            new Symbol("&#191;", Color.BLACK, color)    
        );
        this.color = color;
        this.state = state;
    }
    public Color getColor() {
        return color;
    }
    /**
     * Get the state of this key switch. Moving from one state to the
     * other triggers a color event on the board
     * @return  on or off
     */
    public State getState() {
        return state;
    }
    @Override
    public void onEnter(Event event, Agent agent, Cell from, Cell to) {
        event.cancel();
        if (event.getDirection().isDiagonal()) {
            event.addMessage(to, "You must use it square on");
            return;
        }
        Item item = event.getPlayer().getBag().getSelected();
        if (item instanceof Key) {
            if (((HasColor)item).getColor() == color) {
                TerrainUtils.toggleCellState(to, state);
                event.getBoard().trigger(color);
            } else {
                event.addMessage(to, "That key is the wrong color");
            }
        } else {
            event.addMessage(to, "This switch requires a key to operate");
        }
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new Serializer() {
        public Piece create(String[] args) {
            return new KeySwitch(Color.byName(args[1]), State.byName(args[2]));
        }
        public String store(Piece piece) {
            KeySwitch s = (KeySwitch)piece;
            return Util.format("KeySwitch|{0}|{1}", s.color.getName(), s.state.getName());
        }
        public Piece example() {
            return new KeySwitch(Color.STEELBLUE, State.ON);
        }
        public String template(String key) {
            return "KeySwitch|{color}|{state}";
        }
    };
}
