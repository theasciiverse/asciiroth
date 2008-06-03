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
import java.util.List;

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
    // private String modalMessage;
    // private Map<Cell, List<String>> messages;
    private CellMessageModalPanel modalPanel;
    
    private List<CellMessagePanel2> panels;
    
    public MessageManager(HasBoard hasBoard) {
        this.hasBoard = hasBoard;
        // this.messages = new HashMap<Cell, List<String>>();
        // this.modalPanel = new CellMessageModalPanel();
        this.panels = new ArrayList<CellMessagePanel2>();
    }
    public void onGamePaused() {
        hideMessages();
    }
    public void onGameResumed() {
    }
    public void modalMessage(String message) {
        Cell current = hasBoard.getBoard().getCurrentCell();
        modalPanel.setMessage(message);
        modalPanel.display( current.getTd() );
    }
    
    public void message(Cell cell, String message) {
        CellMessagePanel2 panel = getMessagePanel(cell.getTd());
        panel.addMessage(message);
        displayPanel(panel);
    }
    
    public void hideMessages() {
        // modalMessage = null;
        // messages.clear();
        for (CellMessagePanel2 panel : panels) {
            panel.reset(null);
            panel.hide();
        }
    }
    
    // TODO Rename to displayInventory(), and target when this is called?
    public void displayMessages() {
        Cell current = hasBoard.getBoard().getCurrentCell();
        if (!current.isBagEmpty()) {
            StringBuilder sb = new StringBuilder();
            if (current.getBag().size() > 10) {
                sb.append("Use 'r' to rotate items in list");
            }
            int len = (current.getBag().size() <= 10) ? current.getBag().size() : 10;
            for (int i=0; i < len; i++) {
                int j = (i < 9) ? (i+1) : 0;
                Bag.Entry entry = (Bag.Entry)current.getBag().asEntryList().get(i);
                sb.append(j + ". ");
                sb.append(Util.renderSymbolAndLabel(
                    hasBoard.getBoard().isOutside(), (Item)entry.getPiece(), entry.getCount()));
                sb.append("<br/>");
            }
            message(current, sb.toString());
        }
    }
    
    private CellMessagePanel2 getMessagePanel(Element el) {
        CellMessagePanel2 found = null;
        // Already a panel for this cell?
        for (CellMessagePanel2 panel : panels) {
            if (panel.getTd() == el) {
                found = panel;
                break;
            }
        }
        // No, so find a panel that's not in use
        if (found == null) {
            for (CellMessagePanel2 panel : panels) {
                if (!panel.isInUse()) {
                    found = panel;
                    found.reset(el);
                    break;
                }
            }
        }
        // Not event that... have to add to cache
        if (found == null) {
            found = new CellMessagePanel2();
            panels.add(found);
            found.reset(el);
        }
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
        int bottom = (panel.getAbsoluteTop() + panel.getOffsetHeight() + 5);
        Log.get().debug("Bottom is at: " + bottom + " and clientHeight is: " + Window.getClientHeight());
        if ((panel.getAbsoluteLeft() > 5) && (bottom < Window.getClientHeight())) {
            Log.get().debug("clean");
        } else {
            Log.get().debug("Not clean");
        }
        return (panel.getAbsoluteLeft() > 5) && (bottom < Window.getClientHeight());
    }
    
    private void displayPanel(CellMessagePanel2 panel) {
        for (int i=0; i < POSITIONS.length; i++) {
            POSITIONS[i].position(panel);
            if (cleanPosition(panel)) {
                return;
            }
        }
        Log.get().debug("panel ran out of positions: " + panel.label.getHTML());
    }
    
    private interface Positioner {
        public void position(final CellMessagePanel2 panel);
    }
    
    private static final Positioner RightDownPositioner = new Positioner() {
        public void position(final CellMessagePanel2 panel) {
            Log.get().debug("-- RightDownPositioner");
            final int top = panel.getTd().getAbsoluteTop();
            final int left = panel.getTd().getAbsoluteLeft() + panel.getTd().getOffsetWidth() + 6;
            panel.setPopupPositionAndShow(new PositionCallback() {
                public void setPosition(int offsetWidth, int offsetHeight) {
                    panel.setPopupPosition(left, top);
                }
            });
        }
    };
    // TODO: RightUpPositioner
    private static final Positioner LeftDownPositioner = new Positioner() {
        public void position(final CellMessagePanel2 panel) {
            Log.get().debug("-- LeftDownPositioner");
            final int top = panel.getTd().getAbsoluteTop();
            // The constant offset is necessary or the panel thinks it overlaps with the td itself.
            // I'd actually like the panel to be a little closer to the td.
            final int left = panel.getTd().getAbsoluteLeft() - panel.getOffsetWidth() - 1;
            panel.setPopupPositionAndShow(new PositionCallback() {
                public void setPosition(int offsetWidth, int offsetHeight) {
                    panel.setPopupPosition(left, top);
                }
            });
        }
    };
    private static final Positioner LeftUpPositioner = new Positioner() {
        public void position(final CellMessagePanel2 panel) {
            Log.get().debug("-- LeftUpPositioner");
            final int top = panel.getTd().getAbsoluteTop() + panel.getTd().getOffsetHeight() - panel.getOffsetHeight() + 3;
            // The constant offset is necessary or the panel thinks it overlaps with the td itself.
            // I'd actually like the panel to be a little closer to the td.
            final int left = panel.getTd().getAbsoluteLeft() - panel.getOffsetWidth() - 1;
            panel.setPopupPositionAndShow(new PositionCallback() {
                public void setPosition(int offsetWidth, int offsetHeight) {
                    panel.setPopupPosition(left, top);
                }
            });
        }
    };
    private static final Positioner BelowPositioner = new Positioner() {
        public void position(final CellMessagePanel2 panel) {
            Log.get().debug("-- BelowPositioner");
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
            Log.get().debug("-- AbovePositioner");
            final int top = panel.getTd().getAbsoluteTop() - panel.getOffsetHeight();
            final int left = panel.getTd().getAbsoluteLeft();
            panel.setPopupPositionAndShow(new PositionCallback() {
                public void setPosition(int offsetWidth, int offsetHeight) {
                    panel.setPopupPosition(left, top);
                }
            });
        }
    };
    private static final Positioner[] POSITIONS = {
        RightDownPositioner, /* RightUpPositioner, */ LeftDownPositioner, LeftUpPositioner, BelowPositioner, AbovePositioner
    };
}
