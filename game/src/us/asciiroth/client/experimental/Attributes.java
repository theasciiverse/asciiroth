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
 * In order to make effective use of proxies, limited use can be made of the
 * instanceof operator. Instead, attributes are assigned to pieces to flag basic
 * characteristics of the piece.
 * <p>
 * A bitmask wrapper for managing the attributes of a piece. I'm hoping the GWT
 * compiler just compiles this away.
 * <p>
 * This may be incorporated into the Piece/AbstractPiece classes. It's a lot of
 * rework, and overlaps with flags.
 * 
 */
public class Attributes {
    public static final long PLAYER                         = 1 << 0;
    public static final long TERRESTRIAL                    = 1 << 1;
    public static final long AQUATIC                        = 1 << 2;
    public static final long LAVITIC                        = 1 << 3;
    public static final long FLIER                          = 1 << 4;
    
    public static final long NOT_EDITABLE                   = 1 << 5;
    
    public static final long AMMUNITION                     = 1 << 6;
    public static final long MELEE_WEAPON                   = 1 << 7;
    public static final long RANGED_WEAPON                  = 1 << 8;
    // TODO: There's a huge why for me as to why this must be "&" when player et al
    // must be "|"!!!
    public static final long WEAPON							= (MELEE_WEAPON & RANGED_WEAPON);
    
    public static final long BONE_EATER						= 1 << 9;
    
    public static final long TRAVERSABLE                    = 1 << 10;
    // public static final long FLIABLE                        = 1 << 6;
    public static final long ORGANIC                        = 1 << 11;
    
    
    /*
     * public static final long AMMUNITION = 1 << 0; public static final long
     * MELEE_WEAPON = 1 << 1; public static final long RANGED_WEAPON = 1 << 2;
     * 
     * public static final long PLAYER = 1 << 4; public static final long
     * CONSUMABLE = 1 << 3; public static final long PUSHABLE = 1 << 5;
     * 
     * public static final long PARALYZED = 1 << 6; public static final long
     * STONIFIED = 1 << 7; public static final long FLIER = 1 << 8;
     * 
     * public static final long TERRESTRIAL = 1 << 9; public static final long
     * AQUATIC = 1 << 10; public static final long LAVITIC = 1 << 11;
     * 
     * public static final long DOORLIKE = 1 << 12; public static final long
     * AGENT_BLOCKER = 1 << 13; public static final long FLIER_BLOCKER = 1 <<
     * 14; public static final long ITEM_HOLDER = 1 << 15; public static final
     * long CONSUMED_ON_DROP = 1 << 16;
     * 
     * public static final long PLAYER_ATTACKER = 1 << 17; public static final
     * long PLAYER_TRACKER = 1 << 18; public static final long BONE_TRACKER = 1 <<
     * 19;
     * 
     * public static final long RANDOM_MOVER = 1 << 20;
     */
    
    
    /*
     * Don't remove this. private long atts; public Attributes(long attributes) {
     * atts = attributes; } public void add(long attribute) { atts |= attribute; }
     * public void remove(long attribute) { atts &= ~attribute; } public boolean
     * is(long attribute) { return (atts & attribute) == attribute; } public
     * void toggle(long attribute) { atts ^= attribute; }
     */
}
