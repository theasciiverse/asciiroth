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
import us.asciiroth.client.Registry;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.ui.Log;
import us.asciiroth.client.util.Util;

/**
 * An artifact (to me, this means there should only ever be one of these in 
 * any given scenario). It has the curious property that when used, it shoots
 * stonifying bullets out in all directions (at a small cost in health to the
 * player).
 *
 */
public class HelmOfTheAsciiroth extends AbstractItem implements Animated {
    
    private final Stoneray stoneray;
    
    /** Constructor. */
    public HelmOfTheAsciiroth() {
        super("The Helm of the Asciiroth", new Symbol("&Omega;", Color.WHITE).setOutside(Color.BLACK));
        this.stoneray = (Stoneray)Registry.get().getPiece(Stoneray.class);
    }
    @Override
    public void onUse(Event event) {
        for (Direction dir : Direction.getAdjacentDirections()) {
            Event e = Game.get().createEvent();
            Game.get().shoot(e, e.getBoard().getCurrentCell(), e.getPlayer(), stoneray, dir);    
        }
        Game.get().damage(event.getBoard().getCurrentCell(), event.getPlayer(), 10);
    }
    public void onTick(Context ctx, Cell cell, int tick) {
        boolean outside = ctx.getBoard().isOutside();
        Color bg = cell.getTerrain().getSymbol().getBackground(outside);
        Color nbg = Util.oscillate(bg, Color.GREEN, 10, tick);
        
        Log.get().debug("bg:  " + bg.toString());
        Log.get().debug("nbg: " + bg.toString());
        
        Symbol s = new Symbol(symbol.getEntity(), symbol.getColor(false), nbg)
            .setOutside(symbol.getColor(true), nbg);
        Events.get().fireRerender(cell, this, s);
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<HelmOfTheAsciiroth>() {
        public HelmOfTheAsciiroth create(String[] args) {
            return new HelmOfTheAsciiroth();
        }
        public String getTag() { return "Artifacts"; }
    };
}
