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

import us.asciiroth.client.Util;
import us.asciiroth.client.board.Cell;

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
    private Cell lastCell;
    private Timer cellShow;
    private Timer cellHide;
    private Element lastTd;
    
    public CellInfoPanel() {
        super(true, false);
        sinkEvents(Event.ONMOUSEOVER);
        cellHide = new Timer() {
            @Override
            public void run() {
                hide();
            }
        };
        cellShow = new Timer() {
            @Override
            public void run() {
                display();
            }
        };
        content = new HTML();
        content.setStyleName("n-info");
        add(content);
    }
    @Override
    public void onBrowserEvent(com.google.gwt.user.client.Event event) {
        super.onBrowserEvent(event);
        if (event.getTypeInt() == Event.ONMOUSEOVER) {
            hide();
        }
    }
    public void display() {
        content.setHTML( Util.renderCellInfo(lastCell) );
        setPopupPositionAndShow(new PopupPanel.PositionCallback() {
            public void setPosition(int offsetWidth, int offsetHeight) {
                // TODO: We'd like to get the width of the TD
                int left = lastCell.getTd().getAbsoluteLeft() + 30;
                int top = lastCell.getTd().getAbsoluteTop();
                setPopupPosition(left, top);
                cellHide.cancel();
                cellHide.schedule(2000);
            }
        });
    }
    public void onMouseOver(Element td, Cell cell, boolean shifted) {
        cellShow.cancel();
        if (!DialogManager.get().isPaused() /* && td != lastTd */) {
            // This lastTd thing prevents the panel from flickering in 
            // Firefox 2 when you hover over cell with animation.
            lastTd = td;
            lastCell = cell;
            cellShow.schedule(700);
        }
    }
    public void onMouseDown(Element td, Cell cell, boolean shifted) {
        cellShow.cancel();
    }
    public void onMouseUp(Element td, Cell cell, boolean shifted) {
    }
}
