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
package us.asciiroth.editor.client;

import us.asciiroth.client.Registry;
import us.asciiroth.client.board.Board;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Bag;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Piece;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.terrain.Frozen;
import us.asciiroth.client.ui.CenteredPopupPanel;
import us.asciiroth.client.ui.MousyButton;
import us.asciiroth.client.util.Util;

import com.google.gwt.user.client.ui.ClickListener;
import com.google.gwt.user.client.ui.FlexTable;
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.Hyperlink;
import com.google.gwt.user.client.ui.Widget;

public class CellEditor extends CenteredPopupPanel {

    private FlexTable grid;
    private int currentRow;
    
    // Util.renderCellInfo(cell)
    
    public CellEditor(Cell cell) {
        super();
        grid = new FlexTable();
        grid.setStyleName("n-cellEditor");
        grid.setCellSpacing(0);
        grid.setCellPadding(2);
        grid.setWidth("100%");
        grid.getColumnFormatter().setStyleName(0, "n-ceSymbol");
        grid.getColumnFormatter().setStyleName(0, "n-ceKey");
        grid.getColumnFormatter().setStyleName(0, "n-ceCommands");
        
        addComponent(grid);

        renderCell(cell);
        grid.getFlexCellFormatter().setRowSpan(0, 3, currentRow);
        
        FlowPanel panel = new FlowPanel();
        panel.setStyleName("n-ceRightPanel");
        addCellCommands(panel, cell);
        addComponent(panel);
        
        addButton(new MousyButton("5em", "Close", new ClickListener() {
            public void onClick(Widget sender) {
                hide();  
              }
        }));
    }
    
    private void addCellCommands(final FlowPanel panel, final Cell cell) {
        final CellEditor that = this;
        Hyperlink startHere = new Hyperlink("Start Player Here", "starthere");
        startHere.addClickListener(new ClickListener() {
            public void onClick(Widget sender) {
                Editor.get().setDirty(true);
                Board board = Editor.get().getBoard();
                board.setStartXY(cell.getX(), cell.getY());
                that.hide();
            }
        });
        panel.add(startHere);
        Hyperlink frozen = new Hyperlink("Make Frozen", "frozen");
        frozen.addClickListener(new ClickListener() {
            public void onClick(Widget sender) {
                Editor.get().setDirty(true);
                if (!(cell.getTerrain() instanceof Frozen)) {
                    cell.setTerrain(new Frozen(cell.getTerrain()), true);
                }
                that.hide();
            }
        });
        panel.add(frozen);
    }
    
    private void renderCell(Cell cell) {
        while(grid.getRowCount() > 0) {
            grid.removeRow(grid.getRowCount()-1);    
        }
        addRow(cell, cell.getTerrain(), 1);
        for (Bag<Item>.Entry<Item> entry : cell.getBag().asEntryList()) {
            addRow(cell, entry.getPiece(), entry.getCount());
        }
        if (cell.getAgent() != null) {
            addRow(cell, cell.getAgent(), 1);
        }
    }
    
    private void addRow(final Cell cell, final Piece piece, int count) {
        // Symbol
        grid.setHTML(currentRow, 0, Util.renderSymbolAndLabel(false, piece, count));
        // Key, which tells us a lot about this item that otherwise we can't see
        String key = Registry.get().getKey(piece);
        grid.setText(currentRow, 1, key);
        
        // Commands.
        Hyperlink def = null;
        if (piece instanceof Terrain) {
            def = new Hyperlink("Default", "def");
            def.addClickListener(new ClickListener() {
                public void onClick(Widget sender) {
                    Editor.get().setDirty(true);
                    cell.setTerrain(Editor.get().getBoardEditor().getDefaultTerrain(), true);
                    renderCell(cell);
                }
            });
            grid.setWidget(currentRow++, 2, def);
        } else if (piece instanceof Item) {
            def = new Hyperlink("Add", "add");
            def.addClickListener(new ClickListener() {
                public void onClick(Widget sender) {
                    Editor.get().setDirty(true);
                    cell.getBag().add((Item)piece);
                    renderCell(cell);
                }
            });
            grid.setWidget(currentRow, 2, def);
            def = new Hyperlink("Remove", "remove");
            def.addClickListener(new ClickListener() {
                public void onClick(Widget sender) {
                    Editor.get().setDirty(true);
                    cell.getBag().remove((Item)piece);
                    renderCell(cell);
                }
            });
            grid.setWidget(currentRow++, 3, def);
        } else if (piece instanceof Agent) {
            def = new Hyperlink("Remove", "remove");
            def.addClickListener(new ClickListener() {
                public void onClick(Widget sender) {
                    Editor.get().setDirty(true);
                    cell.removeAgent((Agent)piece);
                    renderCell(cell);
                }
            });
            grid.setWidget(currentRow++, 2, def);
        }
    }
    
}
