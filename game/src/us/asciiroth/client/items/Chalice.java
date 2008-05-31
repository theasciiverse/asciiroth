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
package us.asciiroth.client.items;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;
import us.asciiroth.client.event.Events;

/**
 * An artifact from the Atari 2600 game "Adventure". The chalice has
 * no unique capabilities, it is purely an object that is suitable 
 * as a goal for a quest. 
 */
public class Chalice extends AbstractItem implements Animated {

    private static final Symbol[] SYMBOLS = {
        new Symbol("Y", Color.GOLD),
        new Symbol("Y", Color.RED),
        new Symbol("Y", Color.YELLOW).setOutside(Color.BLACK),
        new Symbol("Y", Color.GREEN),
        new Symbol("Y", Color.WHITE)
    };
    /** Constructor. */
    public Chalice() {
        super("The Chalice", SYMBOLS[0]);
    }

    public void onTick(Context ctx, Cell cell, int tick) {
        Events.get().fireRerender(cell, this, SYMBOLS[tick%5]);
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<Chalice>() {
        public Chalice create(String[] args) {
            return new Chalice();
        }
        public String getTag() {
            return "Artifacts";
        }
    };
}
