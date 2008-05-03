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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.event.GameListener;
import us.asciiroth.client.event.MessageListener;
import us.asciiroth.client.ui.CellMessageModalPanel;
import us.asciiroth.client.ui.CellMessagePanel;
import us.asciiroth.client.util.Util;

/**
 * This could be cleverer. I'm so very tired right now.
 *
 */
public class MessageManager implements GameListener, MessageListener {

    private HasBoard hasBoard;
    private String modalMessage;
    private Map<Cell, List<String>> messages;
    // private List<CellMessagePanel2> panels;
    private CellMessageModalPanel modalPanel;
    
    private CellMessagePanel leftPanel;
    private CellMessagePanel rightPanel;
    
    public MessageManager(HasBoard hasBoard) {
        this.hasBoard = hasBoard;
        this.messages = new HashMap<Cell, List<String>>();
        // this.panels = new ArrayList<CellMessagePanel2>();
        this.modalPanel = new CellMessageModalPanel();
        
        this.leftPanel = new CellMessagePanel(true);
        this.rightPanel = new CellMessagePanel(false);
    }
    public void onGamePaused() {
        hideMessages();
    }
    public void onGameResumed() {
    }
    public void modalMessage(String message) {
        modalMessage = message;
    }
    public void message(Cell cell, String message) {
        List<String> list = messages.get(cell);
        if (list == null) {
            list = new ArrayList<String>();
            messages.put(cell, list);
        }
        list.add(message);
    }
    
    public void hideMessages() {
        leftPanel.hide();
        rightPanel.hide();
        /*
        for (CellMessagePanel2 panel : panels) {
            panel.setInUse(false);
            panel.hide();
        }
        */
    }
    
    // Original signature Event event, Cell from, Cell to
    public void displayMessages(Direction direction) {
        
        if (!messages.isEmpty() || modalMessage != null) {
            if (!messages.isEmpty()) {
                Cell from = hasBoard.getBoard().getCurrentCell();
                Cell to = (direction == null) ? null : from.getAdjacentCell(direction);
                if (!from.isBagEmpty()) {
                    if (from.getBag().size() > 10) {
                        message(from, "Use 'r' to rotate items in list");
                    }
                    int len = (from.getBag().size() <= 10) ? from.getBag().size() : 10;
                    for (int i=0; i < len; i++) {
                        int j = (i < 9) ? (i+1) : 0;
                        Bag.Entry entry = (Bag.Entry)from.getBag().entries.get(i);
                        message(from, j + ". " + Util.renderSymbolAndLabel(
                            hasBoard.getBoard().isOutside(), (Item)entry.getPiece(), entry.getCount()));
                    }
                }
                List<String> fromMessages = messages.get(from);
                List<String> toMessages = messages.get(to);
                if (toMessages != null) {
                    if (direction.isWesterly()) {
                        displayPanel(to, toMessages, leftPanel);
                        if (fromMessages != null) {
                            displayPanel(from, fromMessages, rightPanel);
                        }
                    } else {
                        displayPanel(to, toMessages, rightPanel);
                        if (fromMessages != null) {
                            displayPanel(from, fromMessages, leftPanel);
                        }
                    }
                } else if (fromMessages != null){
                    displayPanel(from, fromMessages, rightPanel);
                }
                // Positioning these is really, really, painful. Let's just start with this.
                /*
                for (Cell cell : messages.keySet()) {
                    CellMessagePanel2 panel = getPanel();
                    List<String> m = messages.get(cell);
                    panel.setMessages( m );
                    panel.display( cell.getTd() );
                }
                */
            }
            if (modalMessage != null) {
                Cell current = hasBoard.getBoard().getCurrentCell();
                modalPanel.setMessage(modalMessage);
                modalPanel.display( current.getTd() );
            }
        }
        modalMessage = null;
        messages.clear();
    }
    
    private void displayPanel(Cell from, List fromMessages, CellMessagePanel panel) {
        panel.setMessages( fromMessages );
        panel.display( from.getTd() );
    }
    /*
    private CellMessagePanel2 getPanel() {
        for (CellMessagePanel2 panel : panels) {
            if (!panel.inUse()) {
                panel.setInUse(true);
                return panel;
            }
        }
        CellMessagePanel2 panel = new CellMessagePanel2();
        panel.setInUse(true);
        panels.add(panel);
        return panel;
    }
    */
}
