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

import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.Terrain;

/**
 * Ice. 
 *
 */
public class Ice extends FlatTerrain {
    
    private final Terrain terrain;
    
    /** Constructor. */
    public Ice(Terrain terrain) {
        super("Ice", new Symbol("&#160;", null, Color.LAVENDER));
        if (!(terrain instanceof WaterBase)) {
            throw new RuntimeException("Ice should wrap some kind of water terrain");
        }
        this.terrain = terrain;
    }
    public Terrain getTerrain() {
        return terrain;
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<Ice>() {
        public Ice create(String[] args) {
            return new Ice(unescTerrain(args[1]));
        }
        public Ice example() {
            return new Ice(new Water());
        }
        public String store(Ice i) {
            return "Ice|"+esc(i.terrain);
        }
        public String template(String type) {
            return "Ice|{terrain}";
        }
    };
}
