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

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.util.Util;

import com.google.gwt.user.client.DOM;
import com.google.gwt.user.client.Element;
import com.google.gwt.user.client.Event;
import com.google.gwt.user.client.Timer;
import com.google.gwt.user.client.ui.HTML;
import com.google.gwt.user.client.ui.PopupPanel;

/**
 * This panel appears when you mouse over a cell and provides a legend for 
 * the contents of the cell. 
 *
 */
public class CellInfoPanel extends PopupPanel implements MouseCellListener {
    
    private HTML content;
    private Timer cellInfo;
    private Element lastTd;
    
    public CellInfoPanel() {
        super(true, false);
        sinkEvents(Event.ONMOUSEOVER);
        cellInfo = new Timer() {
            @Override
            public void run() {
                hide();
            }
        };
        content = new HTML();
        content.setStyleName("n-info");
        add(content);
    }
    @Override
    public void onBrowserEvent(com.google.gwt.user.client.Event event) {
        super.onBrowserEvent(event);
        if (DOM.eventGetType(event) == Event.ONMOUSEOVER) {
            hide();
        }
    }
    public void display(final Element td, final Cell cell) {
        StringBuffer sb = new StringBuffer();
        // sb.append(Util.renderSymbolAndLabel(cell.getBoard().isOutside(), cell.getTerrain(), 1));
        sb.append(Util.renderSymbolAndLabel(false, cell.getTerrain(), 1));
        if (cell.getAgent() != null) {
            sb.append("<br/>");
            // sb.append(Util.renderSymbolAndLabel(cell.getBoard().isOutside(), cell.getAgent(), 1));
            sb.append(Util.renderSymbolAndLabel(false, cell.getAgent(), 1));
        }
        if (!cell.getBag().isEmpty()) {
            Item item = cell.getBag().last();
            int count = cell.getBag().getCount(item); 
            sb.append("<br/>");
            // sb.append(Util.renderSymbolAndLabel(cell.getBoard().isOutside(), item, count));
            sb.append(Util.renderSymbolAndLabel(false, item, count));
        }
        content.setHTML(sb.toString());
        setPopupPositionAndShow(new PopupPanel.PositionCallback() {
            public void setPosition(int offsetWidth, int offsetHeight) {
                // TODO: We'd like to get the width of the TD
                int left = DOM.getAbsoluteLeft(td) + 30;
                int top = DOM.getAbsoluteTop(td);
                setPopupPosition(left, top);
                cellInfo.cancel();
                cellInfo.schedule(2000);
            }
        });
    }
    
    public void onMouseDown(Element td, Cell cell, boolean shifted) {
    }
    public void onMouseOver(Element td, Cell cell, boolean shifted) {
        if (!Game.get().isGamePaused() && td != lastTd) {
            // This lastTd thing prevents the panel from flickering in 
            // Firefox 2 when you hover over cell with animation.
            lastTd = td;
            display(td, cell);    
        }
    }
    public void onMouseUp(Element td, Cell cell, boolean shifted) {
    }
}
