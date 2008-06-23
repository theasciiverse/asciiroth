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
package us.asciiroth.client.core;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * In order to make effective use of proxies, limited use can be made of the
 * instanceof operator. Instead, flags are assigned to pieces to flag basic
 * characteristics of the piece.
 * <p>
 * A bitmask wrapper for managing the flags of a piece. I'm hoping the GWT
 * compiler just compiles this away.
 * <p>
 * This may be incorporated into the Piece/AbstractPiece classes. It's a lot of
 * rework, and overlaps with flags.
 * 
 */
public class Flags {
    public static final int PLAYER                         = 1 << 0;
    public static final int TERRESTRIAL                    = 1 << 1;
    
    public static final int TRAVERSABLE                    = 1 << 2; /* Allows travel through */
    public static final int PENETRABLE                     = 1 << 3; /* Allows throwing through/over. */
    public static final int ETHEREAL                       = 1 << 4; /* Stuff that falls on it disappears. */
    
    public static final int AQUATIC                        = (1 << 5) | PENETRABLE | ETHEREAL;
    public static final int LAVITIC                        = (1 << 6) | PENETRABLE | ETHEREAL;
    public static final int FLIER                          = 1 << 7;
    
    public static final int NOT_EDITABLE                   = 1 << 8;
    
    public static final int AMMUNITION                     = 1 << 9;
    public static final int WEAPON                         = 1 << 10;
    public static final int MELEE_WEAPON                   = (1 << 11) | WEAPON;
    public static final int RANGED_WEAPON                  = (1 << 12) | WEAPON;
    public static final int BONE_EATER						= 1 << 13;
    
    public static final int ORGANIC                        = 1 << 14;
    
    public static final int PUSHABLE                       = 1 << 15;
    
    public static final int FIRE_RESISTANT                 = 1 << 16;
    public static final int WATER_RESISTANT                = 1 << 17;
    public static final int THEFT_RESISTANT                = 1 << 18;
    public static final int POISON_RESISTANT               = 1 << 19; 
    public static final int PARALYSIS_RESISTANT            = 1 << 20;
    public static final int POISONED                       = 1 << 21; 
    public static final int TURNED_TO_STONE                = 1 << 22;
    public static final int PARALYZED                      = 1 << 23;

    // Not currently used.
    public static final int BLOCKS_DIAGONALS               = 1 << 24;
    public static final int DETECT_HIDDEN                  = 1 << 25;
    
    public static final String description(int flags) {
        List<String> list = new ArrayList<String>();
        addIfPresent(list, flags, DETECT_HIDDEN, "Detect Hidden");
        addIfPresent(list, flags, FIRE_RESISTANT, "Fire Resistant");
        addIfPresent(list, flags, POISONED, "Poisoned");
        addIfPresent(list, flags, PARALYSIS_RESISTANT, "Paralysis Resistant");
        addIfPresent(list, flags, PARALYZED, "Paralyzed");
        addIfPresent(list, flags, POISON_RESISTANT, "Poison Resistant");
        addIfPresent(list, flags, THEFT_RESISTANT, "Theft Resistant");
        addIfPresent(list, flags, TURNED_TO_STONE, "Turned to Stone");
        addIfPresent(list, flags, WATER_RESISTANT, "Water Resistant");
        StringBuilder sb = new StringBuilder();
        for (Iterator<String> i = list.iterator(); i.hasNext();) {
            sb.append(i.next());
            if (i.hasNext()) {
                sb.append(", ");
            }
        }
        if (sb.length() == 0) {
            sb.append("<em>None</em>");
        }
        return sb.toString();
    }
    
    private static void addIfPresent(List<String> list, int flags, int flag, String label) {
        if ((flags & flag) == flag) {
            list.add(label);
        }
    }
    public static boolean is(int flags, int flag) {
        return ((flags & flag) == flag);
    }
    public static boolean not(int flags, int flag) {
        return ((flags & flag) != flag);
    }
}
