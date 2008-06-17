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

import static us.asciiroth.client.core.Color.BUILDING_WALL;
import static us.asciiroth.client.core.Color.DARKOLIVEGREEN;
import static us.asciiroth.client.core.Color.NEARBLACK;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;

public class VineWall extends AbstractTerrain {
    public VineWall() {
        super("Vine-Covered Wall", 0L,
            new Symbol("&lambda;", DARKOLIVEGREEN, NEARBLACK, DARKOLIVEGREEN, BUILDING_WALL));
    }
    /** Type serializer. */
    public static final Serializer<VineWall> SERIALIZER = new TypeOnlySerializer<VineWall>() {
        public VineWall create(String[] args) {
            return new VineWall();
        }
        public String getTag() {
            return "Terrain";
        }
    };
}
