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
package us.asciiroth.client.experimental;

/**
 * In order to make effective use of proxies, limited use can be made
 * of the instanceof operator. Instead, attributes are assigned to 
 * pieces to flag basic characteristics of the piece. 
 * 
 * A bitmask wrapper for managing the attributes of a piece. I'm 
 * hoping the GWT compiler just compiles this away.
 *
 */
public class Attributes {
    
    public static final int AMMUNITION                      = 1 << 0;
    public static final int MELEE_WEAPON                    = 1 << 1;
    public static final int RANGED_WEAPON                   = 1 << 2;
    
    public static final int PLAYER                          = 1 << 4;
    public static final int CONSUMABLE                      = 1 << 3;
    public static final int PUSHABLE                        = 1 << 5;
    
    public static final int PARALYZED                       = 1 << 6;
    public static final int STONIFIED                       = 1 << 7;
    public static final int FLIER                           = 1 << 8;
    
    public static final int TERRESTRIAL                     = 1 << 9;
    public static final int AQUATIC                         = 1 << 10;
    public static final int LAVITIC                         = 1 << 11;
    
    public static final int DIAGONAL_MOVE_BLOCKER           = 1 << 12;
    public static final int AGENT_BLOCKER                   = 1 << 13;
    public static final int FLIER_BLOCKER                   = 1 << 14;
    public static final int ITEM_HOLDER                     = 1 << 15;
    public static final int CONSUMED_ON_DROP                = 1 << 16;
    
    private int atts;
    
    public Attributes(int attributes) {
        atts = attributes;
    }
    
    public void add(int attribute) {
        atts |= attribute;
    }
    public void remove(int attribute) {
        atts &= ~attribute;
    }
    public boolean is(int attribute) {
        return (atts & attribute) == attribute;
    }
    public void toggle(int attribute) {
        atts ^= attribute;
    }
}
