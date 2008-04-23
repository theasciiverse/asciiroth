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
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.HasColor;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.terrain.Decorator;
import us.asciiroth.client.terrain.Wall;
import us.asciiroth.client.util.Util;

/**
 * A terrain that looks like the terrain it decorates (a constructor
 * is provided for walls), and is for all purposes a wall to the 
 * player, but that does something hackish and useful: when it receives 
 * a color event, it triggers an event of a different color. 
 * <p>
 * Why useful? Let's say you want to have six doors that all open with
 * one key using a key switch. The problem is that you could also use
 * the key to open all six doors individually. With a color relay, 
 * an orange key switch can trigger an orange color event, and the relay
 * can convert this to another color, let's say a blue color event. Now 
 * an orange key can open six blue doors via the orange key switch.
 *
 */
public class ColorRelay extends Decorator implements HasColor {

    private final Color color;
    private final Color relayTo;
    
    private ColorRelay(Terrain terrain, Color from, Color to) {
        super(terrain);
        this.color = from;
        this.relayTo = to;
    }
    private ColorRelay(Color from, Color to) {
        super((Terrain)Registry.get().getPiece(Wall.class));
        this.color = from;
        this.relayTo = to;
    }
    public Color getColor() {
        return color;
    }
    
    @Override
    public void onTriggerInternal(Cell cell) {
        cell.getBoard().trigger(relayTo);
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<ColorRelay>() {
        public ColorRelay create(String[] args) {
            if (args.length == 4) { // type, terrain, color1, color2
                Terrain terrain = unescTerrain(args[1]);
                return new ColorRelay(terrain, Color.byName(args[2]), Color.byName(args[3]));
            } // type, color1, color2
            return new ColorRelay(Color.byName(args[1]), Color.byName(args[2]));
        }
        public ColorRelay example() {
            return new ColorRelay(Color.STEELBLUE, Color.RED);
        }
        public String store(ColorRelay cr) {
            String terrain = esc(cr.terrain);
            return Util.format("ColorRelay|{0}|{1}|{2}", terrain, cr.color.getName(), cr.relayTo.getName());
        }
        public String template(String type) {
            return "ColorRelay|{terrain}|{fromColor}|{toColor}";
        }
    };
}
