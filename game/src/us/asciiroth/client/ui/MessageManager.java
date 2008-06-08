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
import java.util.Date;
import java.util.List;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Bag;
import us.asciiroth.client.core.HasBoard;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.event.GameListener;
import us.asciiroth.client.event.MessageListener;
import us.asciiroth.client.util.Util;

import com.google.gwt.user.client.Element;
import com.google.gwt.user.client.Timer;
import com.google.gwt.user.client.Window;

/**
 * The <code>MessageListener</code> implementation in the game. It manages a cache of 
 * <code>CellMessagePanel</code> instances, positions them so they don't overlap, 
 * and manages their state. 
 *
 */
public class MessageManager extends Timer implements GameListener, MessageListener {

    private HasBoard hasBoard;
    private CellMessageModalPanel modalPanel;
    private MessageList modalMessages;
    private List<CellMessagePanel> panels;
    
    public MessageManager(HasBoard hasBoard) {
        this.hasBoard = hasBoard;
        this.modalPanel = new CellMessageModalPanel();
        this.panels = new ArrayList<CellMessagePanel>();
        this.modalMessages = new MessageList();
        scheduleRepeating(500);
    }
    public void onGamePaused() {
        // clearAllCells();
    }
    public void onGameResumed() {
    }
    @Override
    public void run() {
        long now = new Date().getTime();
        for (CellMessagePanel panel : panels) {
            if (panel.isInUse() && ((panel.getMessageLastAdded()+2000) < now)) {
                panel.hide();
            }
        }
    }
    public void clearAllCells() {
        for (CellMessagePanel panel : panels) {
            panel.hide();
        }
    }
    
    public void modalMessage(String message) {
        modalMessages.add(message);
    }
    public void handleModalMessage() {
        if (!modalMessages.isEmpty()) {
            Cell current = hasBoard.getBoard().getCurrentCell();
            modalPanel.setMessage(modalMessages.toBreakListWithEnterPrompt());
            modalPanel.display( current.getTd() );
            modalMessages.clear();
        }
    }
    
    public void message(Cell cell, String message) {
        CellMessagePanel panel = getMessagePanel(cell.getTd());
        panel.addMessage(message);
        displayPanel(panel);
    }
    
    public void handleInventoryMessaging() {
        displayItemsAtCurrentCell();
        clearCell( hasBoard.getBoard().getCurrentCell() );
        // Any new messages need to replace existing ones.
        for (CellMessagePanel panel : panels) {
            panel.clearMessages();
        }
    }
    public void clearCurrentCell() {
        Cell current = hasBoard.getBoard().getCurrentCell();
        for (CellMessagePanel panel : panels) {
            if (panel.getTd() == current.getTd()) {
                panel.hide();
            }
        }
    }
    /**
     * Hide any messages that would obscure this cell.
     * @param cell
     */
    public void clearCell(Cell cell) {
        for (CellMessagePanel panel : panels) {
            if (panel.overlaps(cell.getTd())) {
                panel.hide();
            }
        }
    }
    private void displayItemsAtCurrentCell() {
        Cell current = hasBoard.getBoard().getCurrentCell();
        if (!current.isBagEmpty()) {
            StringBuilder sb = new StringBuilder();
            if (current.getBag().size() > 10) {
                sb.append("Use 'r' to rotate items in list");
            }
            int len = (current.getBag().size() <= 10) ? current.getBag().size() : 10;
            for (int i=0; i < len; i++) {
                int j = (i < 9) ? (i+1) : 0;
                Bag<Item>.Entry<Item> entry = (Bag<Item>.Entry<Item>)current.getBag().asEntryList().get(i);
                sb.append(j + ". ");
                sb.append(Util.renderSymbolAndLabel(
                    hasBoard.getBoard().isOutside(), (Item)entry.getPiece(), entry.getCount()));
                if (i < (len-1)) {
                    sb.append("<br/>");    
                }
            }
            message(current, sb.toString());
        }
    }
    private CellMessagePanel getMessagePanel(Element el) {
        CellMessagePanel found = null;
        // Already a panel for this cell?
        for (CellMessagePanel panel : panels) {
            if (panel.getTd() == el) {
                found = panel;
                break;
            }
        }
        // No, so find a panel that's not in use
        if (found == null) {
            for (CellMessagePanel panel : panels) {
                if (!panel.isInUse()) {
                    found = panel;
                    found.setTd(el);
                    break;
                }
            }
        }
        // Not event that... have to add to cache
        if (found == null) {
            found = new CellMessagePanel();
            panels.add(found);
            found.setTd(el);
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
    private boolean positionDoesNotOverlap(CellMessagePanel panel) {
        for (CellMessagePanel peer : panels) {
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
        return (panel.getAbsoluteLeft() > 5) && (bottom < Window.getClientHeight());
    }
    
    private void displayPanel(CellMessagePanel panel) {
        for (int i=0; i < POSITIONS.length; i++) {
            POSITIONS[i].position(panel);
            if (positionDoesNotOverlap(panel)) {
                return;
            }
        }
    }
    
    private interface Positioner {
        public void position(final CellMessagePanel panel);
    }
    
    private static final Positioner RightDownPositioner = new Positioner() {
        public void position(final CellMessagePanel panel) {
            final int left = panel.getTd().getAbsoluteLeft() + panel.getTd().getOffsetWidth() + 6;
            final int top = panel.getTd().getAbsoluteTop();
            panel.display(left, top);
        }
    };
    private static final Positioner RightUpPositioner = new Positioner() {
        public void position(final CellMessagePanel panel) {
            final int left = panel.getTd().getAbsoluteLeft() + panel.getTd().getOffsetWidth() + 6;
            final int top = panel.getTd().getAbsoluteTop() - panel.getOffsetHeight() + panel.getTd().getOffsetHeight() + 3;
            panel.display(left, top);
        }
    };
    private static final Positioner LeftDownPositioner = new Positioner() {
        public void position(final CellMessagePanel panel) {
            // The constant offset is necessary or the panel thinks it overlaps with the td itself.
            // I'd actually like the panel to be a little closer to the td.
            final int left = panel.getTd().getAbsoluteLeft() - panel.getOffsetWidth() - 1;
            final int top = panel.getTd().getAbsoluteTop();
            panel.display(left, top);
        }
    };
    private static final Positioner LeftUpPositioner = new Positioner() {
        public void position(final CellMessagePanel panel) {
            // The constant offset is necessary or the panel thinks it overlaps with the td itself.
            // I'd actually like the panel to be a little closer to the td.
            final int left = panel.getTd().getAbsoluteLeft() - panel.getOffsetWidth() - 1;
            final int top = panel.getTd().getAbsoluteTop() + panel.getTd().getOffsetHeight() - panel.getOffsetHeight() + 3;
            panel.display(left, top);
        }
    };
    private static final Positioner BelowPositioner = new Positioner() {
        public void position(final CellMessagePanel panel) {
            final int left = panel.getTd().getAbsoluteLeft() + 3;
            final int top = panel.getTd().getAbsoluteTop() + panel.getTd().getOffsetHeight() + 7;
            panel.display(left, top);
        }
    };
    private static final Positioner AbovePositioner = new Positioner() {
        public void position(final CellMessagePanel panel) {
            final int left = panel.getTd().getAbsoluteLeft();
            final int top = panel.getTd().getAbsoluteTop() - panel.getOffsetHeight();
            panel.display(left, top);
        }
    };
    // Can add more of these if necessary.
    private static final Positioner[] POSITIONS = {
        RightDownPositioner, RightUpPositioner, LeftDownPositioner, 
        LeftUpPositioner, BelowPositioner, AbovePositioner
    };
}
