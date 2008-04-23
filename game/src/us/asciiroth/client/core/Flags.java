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

public class Flags {

    public static final String POISON_RESISTANT     = "Poison Resistant";
    public static final String PARALYSIS_RESISTANT  = "Paralysis Resistant";
    public static final String POISONED             = "Poisoned";
    public static final String EUCLIDEAN_ONE        = "EuclideanOne";
    public static final String EUCLIDEAN_TWO        = "EuclideanTwo";
    public static final String EUCLIDEAN_THREE      = "EuclideanThree";
    
    private Map<String, Boolean> flags;
    
    public Flags() {
        flags = new HashMap<String, Boolean>();
    }
    public void add(String flag, boolean visible) {
        this.flags.put(flag, visible);
        Events.get().fireFlagsChanged(this);
    }
    public boolean remove(String flag) {
        boolean removed = (this.flags.remove(flag) != null);
        Events.get().fireFlagsChanged(this);
        return removed;
    }
    public boolean is(String flag) {
        return (this.flags.keySet().contains(flag));
    }
    public boolean not(String flag) {
        return !is(flag);
    }
    public Iterator iterator() {
        return flags.keySet().iterator();
    }
    public boolean isVisible(String flag) {
        if (is(flag)) {
            return flags.get(flag);
        }
        return false;
    }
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
            for (Iterator i = visibles.iterator(); i.hasNext();) {
                sb.append((String)i.next());
                if (i.hasNext()) {
                    sb.append(", ");
                }
            }
        }
        return sb.toString();
    }
}
