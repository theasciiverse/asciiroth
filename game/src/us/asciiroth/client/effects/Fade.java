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

import static us.asciiroth.client.core.Color.BLACK;
import static us.asciiroth.client.core.Color.NONE;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Effect;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.ui.Log;
import us.asciiroth.client.util.Util;

import com.google.gwt.user.client.Command;

/**
 * Character fading. I give up: the effect animations are stateful. You wouldn't believe
 * the complexity of dealing with one animated piece calling another animated 
 * piece's getSymbol() method, and getting the wrong animation state. No answer is 
 * better, such as storing state in the animation proxies, partial rendering based
 * on the current appearance of the cell, etc.
 *
 */
public class Fade implements Animated, Effect {

    private Command command;
    private Symbol symbol;
    private Symbol currentSymbol;
    
    /**
     * Constructor.
     * @param symbol
     * @param command
     */
    public Fade(Symbol symbol, Command command) {
        this.symbol = symbol;
        this.command = command;
    }
    public String getName() {
        return "Fade";
    }
    public Symbol getSymbol() {
        return currentSymbol;
    }
    public Color getColor() {
        return NONE;
    }
    public boolean isTransient() {
        return true;
    }
    public boolean isAboveAgent() {
        return true;
    }
    public boolean randomSeed() {
    	return false;
    }
    public boolean is(long attribute) {
        return false;
    }
    public boolean not(long attribute) {
        return true;
    }
    public void onTick(Context ctx, Cell cell, int tick) {
        boolean outside = ctx.getBoard().isOutside();
        Color bg = cell.getTerrain().getSymbol().getBackground(outside);
        if (bg == null) {
            bg = BLACK;
        }
        Color fg = Util.oscillate(bg, symbol.getColor(outside), 10, tick);
        
        Log.get().debug("bg: " + bg.toString() + ", fg: " + fg.toString());
        
        if (tick < 10) {
        	Log.get().debug("Colors NOT are equal");
            // The reason we have to assign back to symbol is that the teleporter
            // is also part of the animation and it's looking at getSymbol() when
            // rendering the fade, right in the same loop. If getSymbol() doesn't
            // change, it appears that nothing happens, even though Fade is asking
            // to rerender the cell correctly in all respects. 
            this.currentSymbol = new Symbol(symbol.getEntity(), fg);
            Events.get().fireRerender(cell, this, currentSymbol);
        } else {
        	Log.get().debug("Colors are equal");
            cell.getEffects().remove(this);
            command.execute();
        }
    }
}
