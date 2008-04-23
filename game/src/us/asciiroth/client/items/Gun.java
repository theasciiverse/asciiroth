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
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;

/** 
 * A gun that shoots bullets. (Well, yes, most guns do shoot bullets.)
 */
public class Gun extends AbstractItem {

    private Bullet bullet;
    // private Fireball bullet;
    // private Parabullet bullet;
    
    /** Constructor. */
    private Gun() {
        super("Gun", new Symbol("&#172;", Color.WHITE).setOutside(Color.BLACK));
        // this.bullet = (Parabullet)Registry.get().getPiece(Parabullet.class);
        this.bullet = (Bullet)Registry.get().getPiece(Bullet.class);
        // this.bullet = (Fireball)Registry.get().getPiece(Fireball.class);
    }
    @Override
    public void onThrow(Event event) {
        Game.get().shootItem(event, event.getBoard().getCurrentCell(), bullet, event.getPlayer());
    }
    @Override
    public void onUse(Event event) {
        event.cancel("Use shift-direction to fire at something");
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<Gun>() {
        public Gun create(String[] args) {
            return new Gun();
        }
    };
}
