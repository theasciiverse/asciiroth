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

import us.asciiroth.client.board.Board;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.HasBoard;
import us.asciiroth.client.core.ModifiableSymbol;
import us.asciiroth.client.core.Piece;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.event.CellListener;

import com.google.gwt.core.client.GWT;
import com.google.gwt.user.client.Element;
import com.google.gwt.user.client.ui.RootPanel;

public class BoardView implements CellListener { 

    protected HasBoard hasBoard;
    protected MousyGrid grid;
    protected Element tableEl;
    protected Renderer renderer = GWT.create(Renderer.class);
	
	public BoardView(HasBoard hasBoard) {
        this.hasBoard = hasBoard;
        grid = new MousyGrid(hasBoard, Board.ROWS, Board.COLUMNS);
        grid.setStyleName("n-grid");
        grid.setCellPadding(0);
        grid.setCellSpacing(0);
        RootPanel.get("boardPanel").add(grid);
        tableEl = grid.getElement();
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
    
    public void onCellChanged(Cell cell) {
        ModifiableSymbol sym = cell.getCurrentSymbol(null, null);
        renderer.render(cell.getTd(), sym.getEntity(), sym.getColor(), sym.getBackground());
        /*
        Util.renderSymbol(cell.getTd(), sym.getEntity(), sym.getColor(), sym.getBackground());
        String html = Util.renderSymbol(sym.getEntity(), sym.getColor(), sym.getBackground());
        render(cell.getTd(), html);
        */
    }
    public void onRerender(Cell cell, Piece piece, Symbol symbol) {
        ModifiableSymbol sym = cell.getCurrentSymbol(piece, symbol);
        renderer.render(cell.getTd(), sym.getEntity(), sym.getColor(), sym.getBackground());
        /*
        Util.renderSymbol(cell.getTd(), sym.getEntity(), sym.getColor(), sym.getBackground());
        String html = Util.renderSymbol(sym.getEntity(), sym.getColor(), sym.getBackground());
        render(cell.getTd(), html);
        */
    }
    
    // TODO: 46% of the time of the test.js page is spent here, rendering. There's not 
    // really anything I can do about, either... I don't believe the code gets any more efficient.
    protected native void renderWithoutCache(Element table, int x, int y, String html) /*-{
        table.rows[y].cells[x].innerHTML = html;
    }-*/;
    
    // TODO: I don't have a lot of proof this is faster, because GWT compiles the app very differently
    // depending on which render method you use. It feels a little less jerky, however.
    protected native void render(Element td, String html) /*-{
        td.innerHTML = html;
    }-*/;

    public Element getElementAt(int mapX, int mapY) {
        return grid.getCellFormatter().getElement(mapY, mapX);
    }
}
