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

import static us.asciiroth.client.core.Color.BUILDING_WALL;
import static us.asciiroth.client.core.Color.LESSNEARBLACK;
import static us.asciiroth.client.core.Color.WHITE;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Effect;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.event.Events;

/**
 * Something being smashed apart.
 *
 */
public class Smash implements Animated, Effect {

    private static final Symbol[] SYMBOLS = {
        new Symbol("&lowast;", WHITE, null, BUILDING_WALL, null),
        new Symbol("%", WHITE, null, BUILDING_WALL, null),
        new Symbol("&permil;", WHITE, null, BUILDING_WALL, null),
        new Symbol("&there4;", WHITE, null, BUILDING_WALL, null),
        new Symbol("&there4;", LESSNEARBLACK, null, BUILDING_WALL, null),
    };
    
    public boolean isTransient() {
        return true;
    }
    public boolean isAboveAgent() {
        return false;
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
        if (tick < 5) {
            Events.get().fireRerender(cell, this, SYMBOLS[tick]);
        } else {
            cell.getEffects().remove(this);
        }
    }
    public String getName() {
        return "Smash";
    }
    public Color getColor() {
        return Color.NONE;
    }
    public Symbol getSymbol() {
        return SYMBOLS[0];
    }
}
