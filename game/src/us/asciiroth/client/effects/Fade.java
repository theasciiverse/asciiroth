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
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Effect;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.event.Events;

import com.google.gwt.user.client.Command;
import com.google.gwt.user.client.Timer;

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
    
    /**
     * Constructor.
     * @param event
     * @param command
     */
    public Fade(Symbol symbol, Command command) {
        this.symbol = symbol;
        this.command = command;
    }
    public Color getColor() {
        return Color.NONE;
    }
    public boolean isTransient() {
        return true;
    }
    public void onTick(Context ctx, Cell cell, int tick) {
        if (tick < 20) {
            boolean outside = ctx.getBoard().isOutside();
            Color bgcolor = cell.getTerrain().getSymbol().getBackground(outside);
            if (bgcolor == null) {
                bgcolor = Color.BLACK;
            }
            int blue = adjust(bgcolor.getBlue(), symbol.getColor(outside).getBlue(), 10);
            int green = adjust(bgcolor.getGreen(), symbol.getColor(outside).getGreen(), 10);
            int red = adjust(bgcolor.getRed(), symbol.getColor(outside).getRed(), 10);       
            this.symbol = new Symbol(symbol.getEntity(), new Color(blue, green, red));
            Events.get().fireRerender(cell, this, symbol);
        } else {
            cell.getEffects().remove(this);
            command.execute();
            /* Why?
            Timer timer = new Timer() {
                @Override
                public void run() {
                    command.execute();
                }
            };
            timer.schedule(1);
            */
        }
    }
    private int adjust(int goal, int current, int inc) {
        if (goal > current) {
            return current + inc;
        } else if (goal < current) {
            return current - inc;
        }
        return current;
    }
    public String getName() {
        return "Fade";
    }
    public Symbol getSymbol() {
        return symbol;
    }
}
