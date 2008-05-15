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

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import us.asciiroth.client.Registry;
import us.asciiroth.client.core.Bag;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.ui.Log;

import com.google.gwt.json.client.JSONArray;
import com.google.gwt.json.client.JSONNumber;
import com.google.gwt.json.client.JSONObject;
import com.google.gwt.json.client.JSONString;
import com.google.gwt.json.client.JSONValue;

/**
 * Start with this storing in memory as a JSON data structure.
 *
 */
public class BoardWriter extends WriterBase {
    public String write(Board board, boolean preserveMetadata) {
        JSONObject b = new JSONObject();
        
        // Metadata
        int len = Direction.getMapDirections().size();
        for (int i=0; i < len; i++) {
            Direction dir = (Direction)Direction.getMapDirections().get(i);
            addString(b, dir.getName(), 
                 (preserveMetadata) ? board.getAdjacentBoard(dir) : "");
        }
        addBoolean(b, BoardReader.OUTSIDE_MAP, board.outside);
        addNumber(b, BoardReader.START_X_KEY, board.startX);
        addNumber(b, BoardReader.START_Y_KEY, board.startY);
        addString(b, BoardReader.START_INVENTORY, board.startInventory);
        addString(b, BoardReader.MUSIC, board.music);
        
        Set<JSONObject> pieceSet = new HashSet<JSONObject>();
        Map<Terrain, String> terrain = new HashMap<Terrain, String>();
        int asciiCode = 35; // skipping " character, which is an issue
        
        // Map
        JSONArray array = new JSONArray();
        for (int mapY=0; mapY < Board.ROWS; mapY++) {
            StringBuffer sb = new StringBuffer();
            for (int mapX=0; mapX < Board.COLUMNS; mapX++) {
                Cell cell = board.getCellAt(mapX, mapY);
                
                if (!terrain.containsKey(cell.getTerrain())) {
                    String sym = Character.toString((char)asciiCode++);
                    terrain.put(cell.getTerrain(), sym);
                    sb.append(sym);
                } else {
                    sb.append( (String)terrain.get(cell.getTerrain()) );
                }
                
                // Items
                // TODO: It would be more efficient to record the counts as props
                for (Bag<Item>.Entry<Item> entry : cell.getBag().asEntryList()) {
                    for (int j=0; j < entry.getCount(); j++) {
                        JSONObject obj = new JSONObject();
                        obj.put(BoardReader.X_KEY, new JSONNumber(cell.getX()));
                        obj.put(BoardReader.Y_KEY, new JSONNumber(cell.getY()));
                        obj.put(BoardReader.KEY_KEY, new JSONString(Registry.get().getKey(entry.getPiece())));
                        pieceSet.add(obj);
                    }
                }
                // Agent
                if (cell.getAgent() != null && !(cell.getAgent() instanceof Player)) { 
                    JSONObject obj = new JSONObject();
                    obj.put(BoardReader.X_KEY, new JSONNumber(cell.getX()));
                    obj.put(BoardReader.Y_KEY, new JSONNumber(cell.getY()));
                    obj.put(BoardReader.KEY_KEY, new JSONString(Registry.get().getKey(cell.getAgent())));
                    pieceSet.add(obj);
                }
            }
            array.set(mapY, new JSONString(sb.toString()));
        }
        b.put(BoardReader.DIAGRAM_KEY, array);
        
        // Terrain legend
        JSONObject legend = new JSONObject();
        for (Iterator i = terrain.keySet().iterator(); i.hasNext();) {
            Terrain piece = (Terrain)i.next();
            String sym = (String)terrain.get(piece);
            legend.put(sym, new JSONString(Registry.get().getKey(piece)));
        }
        b.put(BoardReader.TERRAIN_KEY, legend);
        
        array = new JSONArray();
        List<JSONObject> pieceList = new ArrayList<JSONObject>(pieceSet);
        for (int i=0; i < pieceList.size(); i++) {
            array.set(i, (JSONValue)pieceList.get(i));
        }
        b.put(BoardReader.PIECES_KEY, array);

        // TODO: Remove, as well as the view null check in BoardReader
        // This is very slow and doesn't seem to be proving anything anyway, ergh.
        // verifyBoardCorrect(board, b.toString());
        // GWT.log(b.toString(), null);
        return b.toString();
    }
    
    /**
     * Obviously, this is a real performance killer, but the boards are not 
     * getting saved correctly, and I can't pin it down. This should hopefully
     * catch when this happens.
     *
     */
    private void verifyBoardCorrect(Board oldBoard, String json) {
        Player player = new Player(null);
        Board newBoard = new Board();
        BoardReader reader = new BoardReader();
        reader.read(Game.get().getBoardView(), player, newBoard, json, null);
        
        InfoVisitor oldInfo = new InfoVisitor();
        oldBoard.visit(oldInfo);
        
        InfoVisitor newInfo = new InfoVisitor();
        oldBoard.visit(newInfo);
        
        if (oldInfo.agentHash != newInfo.agentHash) {
            Log.get().debug(json);
            throw new RuntimeException("Agents were not saved correctly...");
        }
        if (oldInfo.itemHash != newInfo.itemHash) {
            Log.get().debug(json);
            throw new RuntimeException("Items were not saved correctly...");
        }
    }
    
    public class InfoVisitor implements BoardVisitor {
        public int agentHash;
        public int itemHash;
        public boolean visit(Cell cell, int range) {
            if (cell.getAgent() != null) {
                // agentHash += 1;
                agentHash += cell.getAgent().getName().hashCode();
            }
            List<Bag<Item>.Entry<Item>> entries = cell.getBag().asEntryList();
            for (int i=0; i < entries.size(); i++) {
                Bag.Entry entry = entries.get(i);
                itemHash += entry.getCount();
                itemHash += entry.getPiece().getName().hashCode();
            }
            return false;
        }
    }
}
