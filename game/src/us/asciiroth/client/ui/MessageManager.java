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
package us.asciiroth.client.ui;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Bag;
import us.asciiroth.client.core.HasBoard;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.event.GameListener;
import us.asciiroth.client.event.MessageListener;
import us.asciiroth.client.util.Util;

import com.google.gwt.user.client.Element;
import com.google.gwt.user.client.Window;
import com.google.gwt.user.client.ui.PopupPanel.PositionCallback;

/**
 * This could be cleverer. I'm so very tired right now.
 *
 */
public class MessageManager implements GameListener, MessageListener {

    private HasBoard hasBoard;
    private String modalMessage;
    private Map<Cell, List<String>> messages;
    private CellMessageModalPanel modalPanel;
    
    private List<CellMessagePanel2> panels;
    
    public MessageManager(HasBoard hasBoard) {
        this.hasBoard = hasBoard;
        this.messages = new HashMap<Cell, List<String>>();
        this.modalPanel = new CellMessageModalPanel();
        this.panels = new ArrayList<CellMessagePanel2>();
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
        modalMessage = null;
        messages.clear();
        for (CellMessagePanel2 panel : panels) {
            panel.setTd(null);
            panel.hide();
        }
    }
    
    public void displayMessages() {
        // Add inventory related messages.
        Cell current = hasBoard.getBoard().getCurrentCell();
        if (!current.isBagEmpty()) {
            if (current.getBag().size() > 10) {
                message(current, "Use 'r' to rotate items in list");
            }
            int len = (current.getBag().size() <= 10) ? current.getBag().size() : 10;
            for (int i=0; i < len; i++) {
                int j = (i < 9) ? (i+1) : 0;
                Bag.Entry entry = (Bag.Entry)current.getBag().asEntryList().get(i);
                message(current, j + ". " + Util.renderSymbolAndLabel(
                    hasBoard.getBoard().isOutside(), (Item)entry.getPiece(), entry.getCount()));
            }
        }
        // Cell-specific non-modal messages
        for (Map.Entry<Cell, List<String>> entry : messages.entrySet()) {
            Cell cell = entry.getKey();
            List<String> messages = entry.getValue();
            
            CellMessagePanel2 panel = getMessagePanel(cell.getTd());
            panel.setMessages(messages);
            displayPanel(panel);
        }
        // Modal message
        if (modalMessage != null) {
            modalPanel.setMessage(modalMessage);
            modalPanel.display( current.getTd() );
        }
    }
    
    private CellMessagePanel2 getMessagePanel(Element el) {
        CellMessagePanel2 found = null;
        for (CellMessagePanel2 panel : panels) {
            if (!panel.isInUse()) {
                found = panel;
                break;
            }
        }
        if (found == null) {
            found = new CellMessagePanel2();
            panels.add(found);
        }
        found.setTd(el);
        Log.get().debug("Panel cache: " + panels.size());
        return found;
    }
    
    /**
     * Does not overlap any other CellPanels, the player's table cell,
     * and does not extend off of the page.
     * @param panel
     * @return  true if the position is good as is.
     */
    private boolean cleanPosition(CellMessagePanel2 panel) {
        for (CellMessagePanel2 peer : panels) {
            if (peer != panel && panel.overlaps(peer)) {
                return false;
            }
        }
        Element td = hasBoard.getBoard().getCurrentCell().getTd();
        if (panel.overlaps(td)) {
            return false;
        }
        // Does it extend off the page? The panel's left is not less than 5 and 
        // it's top plus its height (and padding) are not greater than the window's height
        return (panel.getAbsoluteLeft() > 5) && 
            ((panel.getAbsoluteTop() + panel.getOffsetHeight() + 5) < Window.getClientHeight());
    }
    
    private void displayPanel(CellMessagePanel2 panel) {
        for (int i=0; i < 4; i++) {
            POSITIONS[i].position(panel);
            if (cleanPosition(panel)) {
                return;
            }
        }
    }
    
    private interface Positioner {
        public void position(final CellMessagePanel2 panel);
    }
    
    private static final Positioner LeftPositioner = new Positioner() {
        public void position(final CellMessagePanel2 panel) {
            final int top = panel.getTd().getAbsoluteTop();
            final int left = panel.getTd().getAbsoluteLeft() - panel.getOffsetWidth();
            panel.setPopupPositionAndShow(new PositionCallback() {
                public void setPosition(int offsetWidth, int offsetHeight) {
                    panel.setPopupPosition(left, top);
                }
            });
        }
    };
    private static final Positioner RightPositioner = new Positioner() {
        public void position(final CellMessagePanel2 panel) {
            final int top = panel.getTd().getAbsoluteTop();
            final int left = panel.getTd().getAbsoluteLeft() + panel.getTd().getOffsetWidth() + 6;
            panel.setPopupPositionAndShow(new PositionCallback() {
                public void setPosition(int offsetWidth, int offsetHeight) {
                    panel.setPopupPosition(left, top);
                }
            });
        }
    };
    private static final Positioner BelowPositioner = new Positioner() {
        public void position(final CellMessagePanel2 panel) {
            final int top = panel.getTd().getAbsoluteTop() + panel.getTd().getOffsetHeight() + 7;
            final int left = panel.getTd().getAbsoluteLeft() + 3;
            panel.setPopupPositionAndShow(new PositionCallback() {
                public void setPosition(int offsetWidth, int offsetHeight) {
                    panel.setPopupPosition(left, top);
                }
            });
        }
    };
    private static final Positioner AbovePositioner = new Positioner() {
        public void position(final CellMessagePanel2 panel) {
            final int top = panel.getTd().getAbsoluteTop() - panel.getTd().getOffsetHeight() - 5;
            final int left = panel.getTd().getAbsoluteLeft();
            panel.setPopupPositionAndShow(new PositionCallback() {
                public void setPosition(int offsetWidth, int offsetHeight) {
                    panel.setPopupPosition(left, top);
                }
            });
        }
    };
    private static final Positioner[] POSITIONS = {
        RightPositioner, LeftPositioner, BelowPositioner, AbovePositioner
    };
}
