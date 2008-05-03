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
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.items.Bow;
import us.asciiroth.client.terrain.Decorator;
import us.asciiroth.client.terrain.Wall;
import us.asciiroth.client.util.Util;

/**
 * The equipper is a utility terrain that decorates another terrain and when it 
 * receives a color event, it removes one instance of the indicated item from the 
 * player's inventory. I have no idea what sinister things you can do to the player
 * with this item. 
 *
 */
public class Unequipper extends Decorator {

    private final Item item;

    /**
     * Constructor.
     * @param terrain
     * @param color
     * @param item
     */
    public Unequipper(Terrain terrain, Color color, Item item) {
        super(terrain, color, terrain.getSymbol());
        this.item = item;
    }
    @Override
    public void onColorEventInternal(Context ctx, Cell cell) {
        ctx.getPlayer().getBag().remove(item);
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<Unequipper>() {
        public Unequipper create(String[] args) {
            return new Unequipper(unescTerrain(args[1]), Color.byName(args[2]), unescItem(args[3]));
        }
        public Unequipper example() {
            return new Unequipper(new Wall(), Color.STEELBLUE, new Bow());
        }
        public String store(Unequipper u) {
            return Util.format("Equipper|{0}|{1}|{2}", esc(u.terrain), u.color.getName(), esc(u.item));
        }
        public String template(String type) {
            return "Unequipper|{terrain}|{color}|{item}";
        }
    };
}
