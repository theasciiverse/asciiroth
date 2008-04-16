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
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Piece;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;
import us.asciiroth.client.event.Events;

public class Fountain extends Impassable implements Animated {
    /*
    private static final Symbol[] SYMBOLS = new Symbol[] {
        new Symbol("&#183;", Color.OCEAN, Color.SURF),
        new Symbol("&#8226;", Color.OCEAN, Color.SURF),
        new Symbol("&#111;", Color.OCEAN, Color.SURF),
        new Symbol("&#79;", Color.OCEAN, Color.SURF),
        new Symbol("&#169;", Color.OCEAN, Color.SURF)
    };
    */
    private static final Symbol[] SYMBOLS = new Symbol[] {
        new Symbol("&#183;", Color.SURF, Color.OCEAN),
        new Symbol("&#8226;", Color.SURF, Color.OCEAN),
        new Symbol("&#111;", Color.SURF, Color.OCEAN),
        new Symbol("&#79;", Color.SURF, Color.OCEAN),
        new Symbol("&#169;", Color.SURF, Color.OCEAN)
    };
    
    public Fountain() {
        super("Fountain", SYMBOLS[4]);
    }

    public void onTick(Cell cell, int tick) {
        if (tick%3==0) { // So it's 3, 6, 9, 12, 15
            Events.get().fireRerender(cell, this, SYMBOLS[(tick %15)/3]);    
        }
    }

    public static final Serializer SERIALIZER = new TypeOnlySerializer() {
        public Piece create(String[] args) {
            return new Fountain();
        }
    };
}
