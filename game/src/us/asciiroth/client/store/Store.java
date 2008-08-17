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
package us.asciiroth.client.store;

import java.util.List;
import java.util.Map;

import com.google.gwt.user.client.Command;

/**
 * An interface describing a persistence provider for the game. There are three providers
 * envisioned for 1.0: an in-memory test provider, an AIR provider, and a Google Gears 
 * provider. The latter two use Sqlite to store the game data. Eventually, if the WHAT 5
 * persistence specification is implemented more widely, that might be a more desirable 
 * peristence mechanism.
 *
 */
public interface Store {
    /**
     * Get a list of names for all the current saved games.
     * @return  a list of the names of the currently saved games. 
     */
    public List<String> getSavedGames();
    /**
     * Delete the game with this name.
     * 
     * @param name
     * @param callback
     */
    public void deleteGame(String name, Command callback);
    /**
     * Save the game, including the player and any changed but unsaved maps. Once
     * the save is completed, the optional callback instance will be executed. 
     * @param saveUnderName     the name of the game
     * @param currentName       the current name of the player
     * @param player            the player instance for this game
     * @param boards            a map of boards keyed by their URLs that have changed
     * @param callback          an optional callback command
     */
    public void saveGame(String saveUnderName, String currentName, 
        String player, Map<String, String> boards, Command callback);
    /**
     * Loads the player's JSON data from persistence and provides it to the callback
     * instance. 
     * 
     * @param name      the name of the saved game
     * @param callback  an optional callback to execute after the game loads 
     */
    public void loadGame(String name, StoreLoadCallback callback);
    /**
     * Load the board for the saved game indicated, with the given URL (this is the
     * URL as specified in the map data, relative to the root directory of the game). 
     * Loads the board's JSON data from persistence and provides it to the callback 
     * instance. 
     *
     * 
     * @param name      the name of the saved game
     * @param url       the url of the board (
     * @param callback
     */
    public void loadBoard(String name, String url, StoreLoadCallback callback);
    
    /**
     * A bit of a hack... in AIR, this presents a directory browsing dialog, and
     * the callback is passed not JSON, but a file path to a directory which can 
     * then be used to attempt to load a scenario from disk. 
     * @param callback  will be passed the file path to a directory, not a JSON blob
     */
    public void loadScenario(StoreLoadCallback callback);
}
