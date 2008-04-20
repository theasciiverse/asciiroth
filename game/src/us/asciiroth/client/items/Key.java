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

import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.HasColor;
import us.asciiroth.client.core.Piece;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.util.Util;

/**
 * A door key. 
 */
public class Key extends AbstractItem implements HasColor {
    
    private final Color color;
    
    /**
     * Constructor.
     * @param color
     */
    private Key(Color color) {
        super(color.getName()+" Key", new Symbol("&sim;", color));
        this.color = color;
    }
    public Color getColor() {
        return color;
    }
    @Override
    public void onUse(Event event) {
        event.cancel("Try walking toward a door while holding the key.");
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new Serializer() {
        public Piece create(String[] args) {
            return new Key(Color.byName(args[1]));
        }
        public String store(Piece piece) {
            return Util.format("Key|{0}", ((HasColor)piece).getColor().getName());
        }
        public Piece example() {
            return new Key(Color.STEELBLUE);
        }
        public String template(String key) {
            return "Key|{color}";
        }
    };
}
