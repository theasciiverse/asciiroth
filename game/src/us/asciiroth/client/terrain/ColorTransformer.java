/**
 * Copyright 2008 Alx Dark
 * 
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *     http://www.apache.org/licenses/LICENSE-2.0
 *     
 * Unless required by applicable law or agreed toColor in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.    
 */
package us.asciiroth.client.terrain;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Bag;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.HasColor;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Piece;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.effects.InFlightItem;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.util.Util;

/**
 * When the player traverses this terrain type, any items in inventory 
 * that have the "from" color, are converted into items with the "to" 
 * color. So blue items are converted to orange items, for example. This 
 * is true even if the items are thrown across this terrain type.   
 *
 */
public class ColorTransformer extends FlatTerrain {

    private final Color fromColor;
    private final Color toColor;
    
    private ColorTransformer(Color fromColor, Color toColor) {
        super(fromColor.getName() + " to " + toColor.getName() + " Transformer", 
            new Symbol("2", fromColor, toColor));
        this.fromColor = fromColor;
        this.toColor = toColor;
    }
    public boolean canEnter(Agent agent, Direction direction, Cell from, Cell to) {
        return true;
    }
    public boolean canExit(Agent agent, Direction direction, Cell from, Cell to) {
        return true;
    }
    
    @Override
    public void onEnter(Event event, Agent agent, Cell from, Cell to) {
        if (event.getPlayer() == agent) {
            StringBuffer sb = new StringBuffer();
            for (Bag<Item>.Entry<Item> entry : event.getPlayer().getBag().asEntryList()) {
                Item item = entry.getPiece();
                if (item instanceof HasColor && ((HasColor)item).getColor() == fromColor) {
                    sb.append(item.getName() + " changes to the color " + toColor.getName()+ "<br>");
                    // We have toColor do this in place.
                    item = Util.getItemOtherColor((HasColor)item, toColor);
                    entry.setPiece(item);
                    Events.get().fireInventoryChanged(event.getPlayer().getBag());
                }
            }
            if (sb.length() > 0) {
                event.addModalMessage(sb.toString());
            }
        }
    }
    
    @Override
    public void onFlyOver(Event event, Cell cell, InFlightItem flier) {
        Item item = flier.getItem();
        if (item instanceof HasColor && ((HasColor)item).getColor() == fromColor) {
            item = Util.getItemOtherColor((HasColor)item, toColor);
            flier.setItem(item);
        }
        super.onFlyOver(event, cell, flier);
    }
    
    /** Type serializer. */
    public static final Serializer SERIALIZER = new Serializer() {
        public Piece create(String[] args) {
            return new ColorTransformer(Color.byName(args[1]), Color.byName(args[2]));
        }
        public Piece example() {
            return new ColorTransformer(Color.STEELBLUE, Color.ORANGE);
        }
        public String store(Piece piece) {
            ColorTransformer ct = (ColorTransformer)piece;
            return Util.format("ColorTransformer|{0}|{1}", ct.fromColor.getName(), ct.toColor.getName());
        }
        public String template(String type) {
            return "ColorTransformer|{fromColor}|{toColor}";
        }
    };
    
}
