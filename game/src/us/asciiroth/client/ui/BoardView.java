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

import java.util.List;

import us.asciiroth.client.board.Board;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.HasBoard;
import us.asciiroth.client.core.ModifiableSymbol;
import us.asciiroth.client.core.Piece;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.event.CellListener;
import us.asciiroth.client.event.GameListener;
import us.asciiroth.client.util.ListMatrix;
import us.asciiroth.client.util.Util;

import com.google.gwt.user.client.Element;
import com.google.gwt.user.client.ui.RootPanel;

public class BoardView implements GameListener, CellListener {

    protected HasBoard hasBoard;
    protected MousyGrid grid;
    protected Element tableEl;
    private CellMessagePanel leftPanel;
    private CellMessagePanel rightPanel;
    private CellMessageModalPanel modalPanel;
	
	public BoardView(HasBoard hasBoard) {
        this.hasBoard = hasBoard;
        grid = new MousyGrid(hasBoard, Board.ROWS, Board.COLUMNS);
        grid.setStyleName("n-grid");
        grid.setCellPadding(0);
        grid.setCellSpacing(0);
        RootPanel.get("boardPanel").add(grid);
        leftPanel = new CellMessagePanel(true);
        rightPanel = new CellMessagePanel(false);
        modalPanel = new CellMessageModalPanel();
        tableEl = grid.getElement();
	}


    public void onGamePaused() {
        clearMessages();
    }

    public void onGameResumed() {
    }
    
    public void addMouseCellListener(MouseCellListener listener) {
        grid.addMouseCellListener(listener);
    }
    
    /* Did call this after reading a board, but all the model setters
     * are already painting the board, this was just redundant
    public void renderBoard(Board board) {
        for (int y=0; y < Board.ROWS; ++y) {
            for (int x=0; x < Board.COLUMNS; ++x) {
                board.getCellAt(x, y).render();
            }
        }
    }
    */
    
    public void showMessages(Event event, Cell from, Cell to) {
        if (event.getMessages() == null && event.getModalMessage() == null) {
            return;
        }
        if (event.getMessages() != null) {
            // There's going to be one or two terrain that are the target and origin, 
            // these must be placed to the left/right. Any others just get puffed, 
            // they don't show any message.
            ListMatrix messages = event.getMessages();
            List fromMessages = messages.getAll(from);
            List toMessages = messages.getAll(to);
            if (!toMessages.isEmpty()) {
                if (event.getDirection().isWesterly()) {
                    displayPanel(to, toMessages, leftPanel);
                    if (!fromMessages.isEmpty()) {
                        displayPanel(from, fromMessages, rightPanel);
                    }
                } else {
                    displayPanel(to, toMessages, rightPanel);
                    if (!fromMessages.isEmpty()) {
                        displayPanel(from, fromMessages, leftPanel);
                    }
                }
            } else if (!fromMessages.isEmpty()){
                displayPanel(from, fromMessages, rightPanel);
            }
        }
        // now modal message, which should lay on the top...
        if (event.getModalMessage() != null) {
            // Moving to the west we want a left-leaning dialog, but at that point, it
            // is situated relative to the origin (from) cell even through the modal
            // messages are all about the to cell. This just works... leave it
            modalPanel.isLeft = (event.getDirection() != null && event.getDirection().isWesterly());
            modalPanel.setMessage(event.getModalMessage());
            modalPanel.display( grid.getCellFormatter().getElement(from.getY(), from.getX()) );
            
            /*
            if (event.getDirection() != null && event.getDirection().isWesterly()) {
                modalPanel.isLeft = true;
                modalPanel.setMessage(event.getModalMessage());
                modalPanel.display( grid.getCellFormatter().getElement(from.getY(), from.getX()) );
            } else {
                // This calls into question the whole design of modal messages. Maybe they
                // are always about the from cell. 
                if (to == null) {
                    to = from;
                }
                modalPanel.isLeft = false;
                modalPanel.setMessage(event.getModalMessage());
                modalPanel.display( grid.getCellFormatter().getElement(to.getY(), to.getX()) );
            }
            */
        }
        // TODO: Then puff anything else...
    }

    private void displayPanel(Cell from, List fromMessages, CellMessagePanel panel) {
        panel.setMessages( fromMessages );
        panel.display( grid.getCellFormatter().getElement(from.getY(), from.getX()) );
    }
    
    public void clearMessages() {
        leftPanel.hide();
        rightPanel.hide();
    }
    
    public void onCellChanged(Cell cell) {
        ModifiableSymbol sym = cell.getCurrentSymbol(null, null);
        String html = Util.renderSymbol(sym.getEntity(), sym.getColor(), sym.getBackground());
        render(tableEl, cell.getX(), cell.getY(), html);
    }
    public void onRerender(Cell cell, Piece piece, Symbol symbol) {
        ModifiableSymbol sym = cell.getCurrentSymbol(piece, symbol);
        String html = Util.renderSymbol(sym.getEntity(), sym.getColor(), sym.getBackground());
        render(tableEl, cell.getX(), cell.getY(), html);
    }
    
    // This is faster in firefox, by a smidgeon. But does really seem slower in AIR to me.
    protected native void render2(Element table, int x, int y, String color, String bgcolor, String entity) /*-{
        table.rows[y].cells[x].style.color = color;
        table.rows[y].cells[x].style.backgroundColor = bgcolor;
        table.rows[y].cells[x].style.innerHTML = entity;
    }-*/;
    
    // TODO: 46% of the time of the test.js page is spent here, rendering. There's not 
    // really anything I can do about, either... I don't believe the code gets any more efficient.
    protected native void render(Element table, int x, int y, String html) /*-{
        table.rows[y].cells[x].innerHTML = html;
    }-*/;
}
