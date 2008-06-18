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

import java.util.Iterator;

import us.asciiroth.client.Registry;
import us.asciiroth.client.ui.InputManager;

import com.google.gwt.json.client.JSONObject;
import com.google.gwt.json.client.JSONParser;
import com.google.gwt.json.client.JSONString;
import com.google.gwt.json.client.JSONValue;

public class PlayerReader {

    public static final String BAG_KEY            = "bag";
    public static final String EMPTY_HANDED_KEY   = "EmptyHanded";
    public static final String FLAGS_KEY          = "flags";
    public static final String HEALTH_KEY         = "health";
    public static final String NAME_KEY           = "name";
    public static final String BASE_KEY           = "base";
    public static final String URL_KEY            = "url";
    public static final String X_KEY              = "x";
    public static final String Y_KEY              = "y";
    
    public Player read(InputManager im, String json) {
        // Player player = new Player(inputManager);
    	Player player = null;
        
        JSONValue jsonValue = JSONParser.parse(json);
        JSONObject object = jsonValue.isObject();
        if (object != null) {
            player = new Player(
                im,
        		object.get(NAME_KEY).isString().stringValue(),
        		object.get(BASE_KEY).isString().stringValue(),
        		object.get(URL_KEY).isString().stringValue(),
        		(int)object.get(X_KEY).isNumber().doubleValue(), 
        		(int)object.get(Y_KEY).isNumber().doubleValue()
            );
            /*
            player.setName();
            player.setScenarioURL();
            player.setBoardID();
            player.setStartXY(x, y);
            */
            player.setHealth((int)object.get(HEALTH_KEY).isNumber().doubleValue());
            
            addFlags(player, object);
            addBagItems(player, object);
        }
        return player;
    }
    private void addFlags(Player player, JSONObject object) {
        // As longs don't really exist in JavaScript, use a string to be safe
        JSONString flags = object.get(FLAGS_KEY).isString();
        player.add(Integer.parseInt(flags.stringValue()));
        
        /*
        JSONObject flags = object.get(FLAGS_KEY).isObject();
        for (Iterator<String> i = flags.keySet().iterator(); i.hasNext();) {
            String flag = i.next();
            boolean visible = flags.get(flag).isBoolean().booleanValue();
            
            player.getFlags().add(flag, visible);
        }
        */
    }
    private void addBagItems(Player player, JSONObject object) {
        JSONObject bag = object.get(BAG_KEY).isObject();
        for (Iterator<String> i = bag.keySet().iterator(); i.hasNext();) {
            String key = i.next();
            int count = (int)bag.get(key).isNumber().doubleValue();
            Item item = (Item)Registry.get().getPiece(key);
            for (int j=0; j < count; j++) {
                player.getBag().add(item);
            }
        }
    }
}
