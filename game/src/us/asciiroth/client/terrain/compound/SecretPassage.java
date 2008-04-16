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
package us.asciiroth.client.terrain.compound;

import us.asciiroth.client.Registry;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Piece;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.terrain.Floor;
import us.asciiroth.client.terrain.Wall;
import us.asciiroth.client.util.Util;

/**
 * A very commonly-requested kind of mimic, by my son, Corwin. ;-)
 */
public class SecretPassage extends Mimic {

    /**
     * Constructor.
     * @param color
     */
    public SecretPassage(Color color) {
        super(
            (Terrain)Registry.get().getPiece(Wall.class),
            (Terrain)Registry.get().getPiece(Floor.class),
            color
        );
    }
    
    /** Type serializer. */
    public static final Serializer SERIALIZER = new Serializer() {
        public Piece create(String[] args) {
            return new SecretPassage(Color.byName(args[1]));
        }
        public Piece example() {
            return new SecretPassage(Color.NONE);
        }
        public String store(Piece piece) {
            SecretPassage p = (SecretPassage)piece;
            return Util.format("SecretPassage|{0}", p.getColor().getName());
        }
        public String template(String type) {
            return "SecretPassage|{color}";
        }
        
    };
}
