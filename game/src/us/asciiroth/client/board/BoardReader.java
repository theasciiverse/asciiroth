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
package us.asciiroth.client.board;

import us.asciiroth.client.Registry;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Piece;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.ui.BoardView;

import com.google.gwt.json.client.JSONArray;
import com.google.gwt.json.client.JSONBoolean;
import com.google.gwt.json.client.JSONNumber;
import com.google.gwt.json.client.JSONObject;
import com.google.gwt.json.client.JSONParser;
import com.google.gwt.json.client.JSONString;
import com.google.gwt.json.client.JSONValue;
import com.google.gwt.user.client.Command;

/**
 * The board reader is used by the editor which does not need the player
 * information, so this is stored in the PlayerData object and only read
 * as part of loading a game.
 *
 */
public class BoardReader {
	
    /**
     * The property specifying whether the map represents an 
     * outside or inside area (the player and other pieces may be drawn
     * differently as a result). 
     */
	public static final String OUTSIDE_MAP = "outside";
    /**
     * If provided, and the player does not enter from another map, this is
     * the starting X position of the player on the board.
     */
	public static final String START_X_KEY = "startX";
    /**
     * If provided, and the player does not enter from another map, this is
     * the starting Y position of the player on the board.
     */
	public static final String START_Y_KEY = "startY";
    /**
     * For testing purposes, if the player starts on this map rather than 
     * entering from another map, the player can be assigned a starting 
     * inventory. Comma-separated list of items.
     */
    public static final String START_INVENTORY = "startInv";
    /**
     * Not currently implemented, but there is a property to specify an mp3
     * file in case music is added later.
     */
    public static final String MUSIC = "music";
    /**
     * The property specifying a diagram described using arbitrarily chosen symbols
     * for each cell of the board. Their meaning is described by the <code>DIAGRAM_KEY</code>
     * portion of the map.
     */
	public static final String DIAGRAM_KEY = "diagram";
    /**
     * A property specifying a mapping between the symbols in the diagram and 
     * the terrain they represent. The value of each element in this JSON object
     * are either String keys representing an individual <code>Terrain</code> piece,
     * or an array of pieces, starting with a terrain piece but capable of including
     * items and an agent as well. The latter is useful because it allows the diagram
     * to indicate where items and agents should be placed, rather than having to 
     * specify their x/y coordinates separately. 
     */
	public static final String TERRAIN_KEY = "terrain";
    /**
     * An array of JSON objects that describe the pieces and their location on the 
     * board.  
     */
    public static final String PIECES_KEY  = "pieces";
    /**
     * For a given piece, the String key that describes the piece (essentially its 
     * serialization for the board JSON).
     */
    public static final String KEY_KEY     = "key";
    /**
     * For a given piece, its X coordinate on the board.
     */
    public static final String X_KEY       = "x";
    /**
     * For a given piece, its Y coordinate on the board.
     */
    public static final String Y_KEY       = "y";
    /**
     * Takes a component that can render a cell. Currently BoardView has been
     * able to fill this purpose for both the game and the editor, but another
     * view of the grid can be provided if necessary.
     * 
     */
	public BoardReader() {
	}
    
	/**
	 * Load the map and place the player at the indicated coordinates.
     * @param view     The view; optional but if it exists, the TD element will be 
     *                  cached in the cell for performance reasons
	 * @param player   the current player instance, which communicates the players X/Y 
     *                  position as well as the URL of the board
	 * @param board    the board instance to initialize
	 * @param json     the json to deserialize convert to the board
	 * @param command  an optional callback command to execute when deserialization is done
	 */
    public void read(BoardView view, Player player, Board board, String json, Command command) {
        JSONValue jsonValue = JSONParser.parse(json);
        if (jsonValue == null) {
            throw new RuntimeException("Could not load map (json was null)");
        }
        JSONObject object = jsonValue.isObject();
        if (object == null) {
            throw new RuntimeException("Could not load map (not valid json?)");
        }
        parseOutside(board, object);
        parseAdjacentMaps(board, object);
        parseDiagram(view, board, object);
        parsePieces(board, object);
        parseStartData(player, board, object);
        parseMusic(board, object);
        if (command != null) {
            command.execute();
        }
	}

    private void parseDiagram(BoardView view, Board board, JSONObject object) {
        JSONArray diagram = (JSONArray)object.get(DIAGRAM_KEY);
        if (diagram == null) {
            throw new RuntimeException("Map contains no diagram.");
        }
        JSONObject legend = (JSONObject)object.get(TERRAIN_KEY);
        if (legend == null) {
            throw new RuntimeException("Map contains no terrain legend.");
        }
        String token, key = null;
        Cell cell = null;
        JSONValue value = null;
        // We don't recreate cells, after the first go, we just reinit them
        // 
        // TODO: View is currently allowed to be null because BoardWriter is
        // logging how the JSON it produces is converted back to a board. This
        // check ***HAS*** to be removed for the caching to work again.
        boolean exists = (board.cells[0][0] != null); // view == null || 
        
        for (int mapY=0; mapY < Board.ROWS; mapY++) {
            String row = diagram.get(mapY).isString().stringValue();
            for (int mapX=0; mapX < Board.COLUMNS; mapX++) {
                // Arbitrary token mapped to terrain object.
                token = row.substring(mapX, mapX+1);
                value = legend.get(token);
                if (value == null) {
                    throw new RuntimeException("Token " + token + " not mapped to a piece");
                }
                
                // This is the only place that a cell should ever be created.
                cell = board.cells[mapX][mapY] = (exists) ?
                    cell.init(board) : new Cell(board, view.getCellAt(mapX, mapY), mapX, mapY);
                
                // Find token, retrieve keys from legend. If one (String) it has to 
                // be a terrain. If it's an array, then it represents stuff/agent/
                // terrain on that square, parse all of them, but you have to add
                // terrain to the board first, which is a wrinkle.
                
                // Originally there was one method, addPieceToBoard, that handled all pieces.
                // But bugs arose from maps that were created with a piece that was a terrain
                // that then became an agent, or vice versa, as the border between these is
                // sketchy. So now we specifically check that the type is appropriate for 
                // either the legend or pieces array.
                
                if (value.isString() != null) {
                    key = value.isString().stringValue();
                    addTerrainToBoard(board, cell, key);                        
                } else if (value.isArray() != null) {
                    JSONArray array = value.isArray();
                    for (int i=0, len = array.size(); i < len; i++) {
                        key = array.get(i).isString().stringValue();
                        if (i == 0) {
                            addTerrainToBoard(board, cell, key);    
                        } else {
                            addPieceToBoard(board, cell, key);
                        }
                    }
                }
            }
        }
    }
    private void parsePieces(Board board, JSONObject object) {
        JSONArray pieces = (JSONArray)object.get(PIECES_KEY);
        if (pieces == null) {
            return;
        }
        for (int i=0, len = pieces.size(); i < len; i++) {
            JSONObject itemLoc = (JSONObject)pieces.get(i);
            int mapX = (int)((JSONNumber)itemLoc.get(X_KEY)).doubleValue();
            int mapY = (int)((JSONNumber)itemLoc.get(Y_KEY)).doubleValue();
            Cell cell = board.getCellAt(mapX, mapY);
            String key = itemLoc.get(KEY_KEY).isString().stringValue();
            addPieceToBoard(board, cell, key);
        }
    }
    private void addTerrainToBoard(Board board, Cell cell, String key) {
        if (key == null) {
            return;
        }
        Piece piece = Registry.get().getPiece(key);
        if (piece == null) {
            throw new RuntimeException("Could not find piece with key: " + key);
        }
        if (!(piece instanceof Terrain)) {
            throw new RuntimeException("The key " + key + " was added as terrain, but it is not.");
        }
        cell.setTerrain((Terrain)piece);
    }
    private void addPieceToBoard(Board board, Cell cell, String key) {
        if (key == null) {
            return;
        }
        Piece piece = Registry.get().getPiece(key);
        if (piece == null) {
            throw new RuntimeException("Could not find piece with key: " + key);
        }
        if (piece instanceof Terrain) {
            throw new RuntimeException("The key " + key + " was added as a piece (item/agent), but it is terrain.");
        } else if (piece instanceof Item) {
            cell.getBag().add((Item)piece);
        } else if (piece instanceof Agent) {
            cell.setAgent((Agent)piece);
        }
    }
    private void parseAdjacentMaps(Board board, JSONObject object) {
        int len = Direction.getMapDirections().size();
        for (int i=0; i < len; i++) {
            Direction dir = (Direction)Direction.getMapDirections().get(i);
            JSONString adjacentMap = (JSONString)object.get(dir.getName());
            if (adjacentMap != null) {
                board.setAdjacentBoard(dir.toString(), adjacentMap.stringValue());
            }
        }
    }
    private void parseOutside(Board board, JSONObject object) {
        JSONBoolean outside = (JSONBoolean)object.get(OUTSIDE_MAP);
        board.outside = (outside != null && outside.booleanValue());
    }
    private void parseStartData(Player player, Board board, JSONObject object) {
        // Also record the X/Y start position on the board, for the editor if
        // nothing else.
        JSONNumber mapStartX = (JSONNumber)object.get(START_X_KEY);
        JSONNumber mapStartY = (JSONNumber)object.get(START_Y_KEY);
        if (mapStartX != null && mapStartY != null) {
            board.setStartXY((int)mapStartX.doubleValue(), (int)mapStartY.doubleValue());    
        }
        
        // Now either the player has to have a set a map position
        int startX = player.getStartX(); 
        int startY = player.getStartY();

        // or the board has to have valid start values to position the player
        if (startX == -1 && startY == -1) {
            startX = board.getStartX();
            startY = board.getStartY();
            // Player is being initialized from the board, so also use 
            // test inventory if present.
            parseStartInventory(player, board, object);
        }
        
        // or else it's an error (the board also starts with -1/-1 for startXY, 
        // to show it hasn't been set).
        if (startX == -1 && startY == -1) {
            throw new RuntimeException("XY not specified and not encoded in map");
        }

        // It's still possible the player is not on the board. The editor sets the position
        // to -2/-2 because it really doesn't want the player on the board, at least, not 
        // for the moment. 
        Cell cell = board.getCellAt(startX, startY);
        if (cell != null) {
            cell.setAgent(player);
        }
    }
    private void parseStartInventory(Player player, Board board, JSONObject object) {
        // Expects a comma separated list of valid keys that don't include escaping. 
        // In terms of items I think this is quite adequate as items usually have 
        // color and that's about it.
        JSONString invStr = (JSONString)object.get(START_INVENTORY);
        if (invStr != null) {
            String inventory = invStr.stringValue();
            board.startInventory = inventory;
            String[] items = inventory.split(",");
            for (int i=0; i < items.length; i++) {
                Item item = (Item)Registry.get().getPiece(items[i].trim());
                if (item != null) {
                    player.getBag().add(item);
                }
            }
        }
    }
    private void parseMusic(Board board, JSONObject object) {
        JSONString musicStr = (JSONString)object.get(MUSIC);
        if (musicStr != null) {
            board.music = musicStr.stringValue();
        }
    }
}
