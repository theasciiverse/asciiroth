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

import us.asciiroth.client.Registry;
import us.asciiroth.client.board.WriterBase;
import us.asciiroth.client.items.EmptyHanded;

import com.google.gwt.json.client.JSONObject;

public class PlayerWriter extends WriterBase {
    public String write(Player player, int x, int y) {
        JSONObject b = new JSONObject();
        addString(b, PlayerReader.NAME_KEY, player.getName());
        addString(b, PlayerReader.BASE_KEY, player.getScenarioURL());
        addString(b, PlayerReader.URL_KEY, player.getBoardID());
        addNumber(b, PlayerReader.HEALTH_KEY, player.changeHealth(0));
        addNumber(b, PlayerReader.X_KEY, x);
        addNumber(b, PlayerReader.Y_KEY, y);
        
        /*
        JSONObject flags = new JSONObject();
        for (Iterator<String> i = player.getFlags().iterator(); i.hasNext();) {
            String flag = i.next();
            boolean visible = player.getFlags().isVisible(flag);
            addBoolean(flags, flag, visible);
        }
        b.put(PlayerReader.FLAGS_KEY, flags);
        */
        String flags = Long.toString(player.getFlags());
        addString(b, PlayerReader.FLAGS_KEY, flags);
        
        JSONObject bag = new JSONObject();
        for (Bag<Item>.Entry<Item> entry : player.getBag().asEntryList()) {
            if (!(entry.getPiece() instanceof EmptyHanded)) {
                String key = Registry.get().getKey(entry.getPiece());
                addNumber(bag, key, entry.getCount());    
            }
        }
        b.put(PlayerReader.BAG_KEY, bag);
        return b.toString();
    }
}
