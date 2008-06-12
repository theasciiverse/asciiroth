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
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import us.asciiroth.client.event.Events;

/**
 * Flags is a collection of string labels that indicate the qualitative 
 * state of the player and his or her game. Along with inventory and health,
 * this is the entire game state for a player.
 *
 */
public class Flags {

    public static final String THEFT_RESISTANT      = "Theft Resistant";
    public static final String POISON_RESISTANT     = "Poison Resistant";
    public static final String PARALYSIS_RESISTANT  = "Paralysis Resistant";
    public static final String POISONED             = "Poisoned";
    public static final String EUCLIDEAN_ONE        = "E1";
    public static final String EUCLIDEAN_TWO        = "E2";
    public static final String EUCLIDEAN_THREE      = "E3";
	public static final String TURNED_TO_STONE 		= "Turned to Stone";
	public static final String PARALYZED 			= "Paralyzed";
    
    private Map<String, Boolean> flags;
    
    /*
     * Constructor.
     */
    public Flags() {
        flags = new HashMap<String, Boolean>();
    }
    /**
     * Add a flag and indicate if it should be shown to the player
     * @param flag      the string flag
     * @param visible   should this flag be visible to the player?
     */
    public void add(String flag, boolean visible) {
        this.flags.put(flag, visible);
        Events.get().fireFlagsChanged(this);
    }
    /**
     * Remove the indicated flag.
     * @param flag  the flag to remove
     * @return      true if the flag existed and was removed, false otherwise
     */
    public boolean remove(String flag) {
        boolean removed = (this.flags.remove(flag) != null);
        Events.get().fireFlagsChanged(this);
        return removed;
    }
    /**
     * Does the player have the indicated flag?
     * @param flag
     * @return      true if the flag exists, false otherwise
     */
    public boolean is(String flag) {
        return (this.flags.keySet().contains(flag));
    }
    /**
     * Does the player not have the indicated flag
     * @param flag
     * @return      true if the flag does not exist, false otherwise
     */
    public boolean not(String flag) {
        return !is(flag);
    }
    /**
     * An iterator of all the flags, whether visible to the player or not.
     * @return  iterator of all the String flags
     */
    public Iterator<String> iterator() {
        return flags.keySet().iterator();
    }
    /**
     * Is this flag visible? Currently only used deserialization/
     * @param flag
     * @return  true if this flag is visible
     */
    public boolean isVisible(String flag) {
        if (is(flag)) {
            return flags.get(flag);
        }
        return false;
    }
    /**
     * A comma-separated list of all the player-visible flags.
     * @return  a list of all the player-visible flags
     */
    public String getVisibleFlags() {
        List<String> visibles = new ArrayList<String>();
        for (String flag : flags.keySet()) {
            if (flags.get(flag) == Boolean.TRUE) {
                visibles.add(flag);
            }
        }
        StringBuffer sb = new StringBuffer();
        if (visibles.isEmpty()) {
            sb.append("<em>None</em>");
        } else {
            Collections.sort(visibles);
            for (Iterator<String> i = visibles.iterator(); i.hasNext();) {
                sb.append(i.next());
                if (i.hasNext()) {
                    sb.append(", ");
                }
            }
        }
        return sb.toString();
    }
}
