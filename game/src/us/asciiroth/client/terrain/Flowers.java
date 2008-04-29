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
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.HasColor;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;

/**
 * For my daughter, a purely decorative terrain indicating flowers. 
 * They can be created in many colors. 
 *
 */
public class Flowers extends FlatTerrain implements HasColor {

    private final Color color;
    
    private Flowers(Color color) {
        super("Flowers", new Symbol("&#969;", color, Color.GRASS));
        this.color = color;
    }
    public Color getColor() {
        return color;
    }
    public boolean canEnter(Agent agent, Direction direction, Cell from, Cell to) {
        return true;
    }
    public boolean canExit(Agent agent, Direction direction, Cell from, Cell to) {
        return true;
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new Serializer<Flowers>() {
        public Flowers create(String[] args) {
            return new Flowers(Color.byName(args[1]));
        }
        public Flowers example() {
            return new Flowers(Color.PINK);
        }
        public String store(Flowers f) {
            return "Flowers|" + f.color.getName();
        }
        public String template(String type) {
            return "Flowers|{color}";
        }
    };
}
