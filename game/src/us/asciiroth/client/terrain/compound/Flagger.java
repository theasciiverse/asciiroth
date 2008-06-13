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
 * A utility decorator; when it receives a color event it applies the indicated 
 * flag to the player.  
 *
 */
public class Flagger extends Decorator {

    private final String flag;
    private final boolean visible;
    
    /**
     * Constructor.
     * @param terrain
     * @param color
     * @param flag
     * @param visible
     */
    public Flagger(Terrain terrain, Color color, String flag, boolean visible) {
        super(terrain, 0L, color);
        this.flag = flag;
        this.visible = visible;
    }
    public Terrain proxy(Terrain terrain) {
        return new Flagger(terrain, color, flag, visible);
    }
    @Override
    public void onColorEventInternal(Context ctx, Cell cell) {
        ctx.getPlayer().getFlags().add(flag, visible);
    }
    /** Type serializer. */
    public static final Serializer<Flagger> SERIALIZER = new BaseSerializer<Flagger>() {
        public Flagger create(String[] args) {
            return new Flagger(unescTerrain(args[1]), Color.byName(args[2]), args[3], isTrue(args[4]));
        }
        public Flagger example() {
            return new Flagger(new Wall(), Color.STEELBLUE, "test", true);
        }
        public String store(Flagger f) {
            return Util.format("Flagger|{0}|{1}|{2}|{3}", esc(f.terrain), f.color.getName(),
                f.flag, Boolean.toString(f.visible));
        }
        public String template(String type) {
            return "Flagger|{terrain}|{color}|{flag}|{visible}";
        }
        public String getTag() {
            return "Utility Terrain";
        }
    };
}
