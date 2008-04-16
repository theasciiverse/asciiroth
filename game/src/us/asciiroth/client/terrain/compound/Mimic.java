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

import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.HasColor;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.core.TerrainProxy;
import us.asciiroth.client.terrain.Decorator;
import us.asciiroth.client.terrain.Floor;
import us.asciiroth.client.terrain.Wall;
import us.asciiroth.client.util.Util;

/**
 * A mimic looks like one kind of terrain, but is entirely another kind
 * of terrain in behavior. Hidden passageways fall into this category.
 *
 */
public class Mimic extends Decorator implements TerrainProxy, HasColor {

    private final Color color;
    private final Terrain appearsAs;
    
    /**
     * Constructor
     * @param appearsAs     the terrain this terrain will appear to be
     * @param actual        the terrain this terrain will behave as
     * @param color         the color of this terrain for color events
     */
    public Mimic(Terrain appearsAs, Terrain actual, Color color) {
        super(actual);
        this.appearsAs = appearsAs;
        this.color = color;
    }
    public Color getColor() {
        return color;
    }
    public Terrain getProxiedTerrain() {
        return appearsAs;
    }
    public Symbol getSymbol() {
        return appearsAs.getSymbol();
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<Mimic>() {
        public Mimic create(String[] args) {
            Terrain appearsAs = unescTerrain(args[1]);
            Terrain actual = unescTerrain(args[2]);
            return new Mimic(appearsAs, actual, Color.byName(args[3]));
        }
        public Mimic example() {
            return new Mimic(new Wall(), new Floor(), Color.STEELBLUE);
        }
        public String store(Mimic m) {
            String t1 = esc(m.appearsAs);
            String t2 = esc(m.terrain);
            return Util.format("Mimic|{0}|{1}|{2}", t1, t2, m.color.getName());
        }
        public String template(String type) {
            return "Mimic|{appearsAsTerrain}|{actualTerrain}|{color}";
        }
    };
    
}
