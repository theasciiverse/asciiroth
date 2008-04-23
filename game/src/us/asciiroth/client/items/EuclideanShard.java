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
import us.asciiroth.client.core.HasColor;
import us.asciiroth.client.core.Piece;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;

/**
 * A component that is necessary to activate a Euclidean 
 * engine, and those are necessary to power a Euclidean 
 * Transporter. A very difficult type of piece to activate,
 * and the focus of the TOA scenario.
 *
 */
public class EuclideanShard extends AbstractItem implements HasColor {

    private final Color color;
    
    private EuclideanShard(Color color) {
        super(color.getName() + " Euclidean Shard", new Symbol("&diams;", color));
        this.color = color;
    }
    public Color getColor() {
        return this.color;
    }

    /** Type serializer. */
    public static final Serializer SERIALIZER = new Serializer() {
        public Piece create(String[] args) {
            return new EuclideanShard(Color.byName(args[1]));
        }
        public Piece example() {
            return new EuclideanShard(Color.STEELBLUE);
        }
        public String store(Piece piece) {
            EuclideanShard es = (EuclideanShard)piece;
            return "EuclideanShard|"+es.color.getName();
        }
        public String template(String type) {
            return "EuclideanShard|{color}";
        }
    };
}
