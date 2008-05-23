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
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.core.TypeOnlySerializer;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.items.GlassEye;
import us.asciiroth.client.terrain.Floor;
import us.asciiroth.client.terrain.Wall;

/**
 * A very commonly-requested kind of mimic, by my son, Corwin. ;-) It looks like 
 * wall but actually it's a corridor. 
 * <p>
 * TODO: I would like to introduce a complementary piece to actually find these 
 * secret passages somehow, but the game doesn't provide any obvious mechanic to 
 * do this.
 */
public class SecretPassage extends Mimic {

    /**
     * Constructor.
     * @param color
     */
    private SecretPassage() {
        super(
            (Terrain)Registry.get().getPiece(Wall.class),
            (Terrain)Registry.get().getPiece(Floor.class),
            Color.NONE
        );
    }
    @Override
    public void onAdjacentTo(Context context, Cell cell) {
        Item item = context.getPlayer().getBag().getSelected();
        if (item instanceof GlassEye) {
            Events.get().fireRerender(cell, this, terrain.getSymbol());    
        }
    }
    @Override
    public void onNotAdjacentTo(Context context, Cell cell) {
        Events.get().fireRerender(cell, this, appearsAs.getSymbol());
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<SecretPassage>() {
        public SecretPassage create(String[] args) {
            return new SecretPassage();
        }
    };
}
