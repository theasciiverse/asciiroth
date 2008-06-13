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

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.terrain.Decorator;
import us.asciiroth.client.terrain.Wall;
import us.asciiroth.client.util.Util;

/**
 * A utility decorator; when it receives a color event it removes the indicated 
 * flag from the player (it does nothing if the flag is not present). 
 *
 */
public class Unflagger extends Decorator {

    private final String flag;
    
    /**
     * Constructor.
     * @param terrain
     * @param color
     * @param flag
     */
    public Unflagger(Terrain terrain, Color color, String flag) {
        super(terrain, 0L, color);
        if (flag == null) {
            throw new RuntimeException("Flag cannot be null");
        }
        this.flag = flag;
    }
    public Terrain proxy(Terrain terrain) {
        return new Unflagger(terrain, color, flag);
    }
    @Override
    public void onColorEventInternal(Context ctx, Cell cell) {
        ctx.getPlayer().getFlags().remove(flag);
    }
    /** Type serializer. */
    public static final Serializer<Unflagger> SERIALIZER = new BaseSerializer<Unflagger>() {
        public Unflagger create(String[] args) {
            return new Unflagger(unescTerrain(args[1]), Color.byName(args[2]), args[3]);
        }
        public Unflagger example() {
            return new Unflagger(new Wall(), Color.STEELBLUE, "test");
        }
        public String store(Unflagger f) {
            return Util.format("Unflagger|{0}|{1}|{2}", esc(f.terrain), f.color.getName(), f.flag);
        }
        public String template(String type) {
            return "Unflagger|{terrain}|{color}|{flag}";
        }
        public String getTag() {
            return "Utility Terrain";
        }
    };
}
