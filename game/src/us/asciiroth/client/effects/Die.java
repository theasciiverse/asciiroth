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
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Effect;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.event.Events;

/**
 * Agent has died. Don't currently use this effect.
 *
 */
public class Die extends AbstractPiece implements Animated, Effect {

    private static final Symbol[] FRAMES = new Symbol[] {
        new Symbol("*", Color.BLACK, Color.RED),
        new Symbol("|", Color.RED),
        new Symbol("/", Color.RED),
        new Symbol("-", Color.RED),
        new Symbol("\\", Color.RED),
        new Symbol("|", Color.RED),
        new Symbol("/", Color.RED),
        new Symbol("-", Color.RED)
    };
    
    /** Constructor. */
    public Die() {
        super("Death Effect", 0L, FRAMES[0]);
    }
    public void onTick(Context ctx, Cell cell, int tick) {
        if (tick < FRAMES.length) {
            Events.get().fireRerender(cell, this, FRAMES[tick]);
        } else {
            cell.getEffects().remove(this);
        }
    }
    public boolean randomSeed() {
    	return false;
    }
    public boolean isTransient() {
        return true;
    }
    public boolean isAboveAgent() {
        return true;
    }
}
