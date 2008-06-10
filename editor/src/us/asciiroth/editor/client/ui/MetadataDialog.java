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
package us.asciiroth.editor.client.ui;

import us.asciiroth.client.board.Board;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.ui.CenteredPopupPanel;
import us.asciiroth.client.ui.Log;
import us.asciiroth.client.ui.MousyButton;
import us.asciiroth.editor.client.Editor;

import com.google.gwt.user.client.ui.ClickListener;
import com.google.gwt.user.client.ui.FlexTable;
import com.google.gwt.user.client.ui.FlowPanel;
import com.google.gwt.user.client.ui.RadioButton;
import com.google.gwt.user.client.ui.TextBox;
import com.google.gwt.user.client.ui.Widget;

public class MetadataDialog extends CenteredPopupPanel {
    
    private RadioButton outside;
    private RadioButton notOutside;
    
    private TextBox startX;
    private TextBox startY;
    private TextBox startInventory;
    private TextBox music;
    private TextBox north;
    private TextBox south;
    private TextBox east;
    private TextBox west;
    private TextBox up;
    private TextBox down;
    
    private FlexTable table;
    private int rowCount;
    private void addRow(String text, Widget widget) {
        table.setText(rowCount, 0, text);
        table.setWidget(rowCount, 1, widget);
        rowCount++;
    }
    
    public MetadataDialog() {
        super();
        setWidth("300px");
        
        table = new FlexTable();
        addComponent(table);
        
        outside = new RadioButton("outside", "Yes");
        notOutside = new RadioButton("outside", "No");
        FlowPanel panel = new FlowPanel();
        panel.add(outside);
        panel.add(notOutside);
        addRow("Is the map outside?", panel);
        
        startX = new TextBox();
        addRow("Player starts at X", startX);
        
        startY = new TextBox();
        addRow("Player starts at Y", startY);
        
        startInventory = new TextBox();
        addRow("Player starts with items", startInventory);
        
        music = new TextBox();
        addRow("Music", music);
        
        north = new TextBox();
        addRow("North map", north);
        
        south = new TextBox();
        addRow("South map", south);
        
        east = new TextBox();
        addRow("East map", east);
        
        west = new TextBox();
        addRow("West map", west);
        
        up = new TextBox();
        addRow("Up map", up);
        
        down = new TextBox();
        addRow("Down map", down);
        
        addButton(new MousyButton("5em", "OK", new ClickListener() {
            public void onClick(Widget sender) {
                Editor.get().setDirty(true);
                Board board = Editor.get().getBoard();
                board.setOutside(outside.isChecked());
                board.setStartXY(parseInt(startX.getText()), parseInt(startY.getText()));
                board.setAdjacentBoard(Direction.NORTH.getName(), north.getText());
                board.setAdjacentBoard(Direction.SOUTH.getName(), south.getText());
                board.setAdjacentBoard(Direction.EAST.getName(), east.getText());
                board.setAdjacentBoard(Direction.WEST.getName(), west.getText());
                board.setAdjacentBoard(Direction.UP.getName(), up.getText());
                board.setAdjacentBoard(Direction.DOWN.getName(), down.getText());
                board.setStartInventory(startInventory.getText());
                board.setMusic(music.getText());
                hide();
            }
        }));
        addButton(new MousyButton("5em", "Cancel", new ClickListener() {
            public void onClick(Widget sender) {
                hide();
            }
        }));
    }
    private int parseInt(String value) {
        Log.get().debug("Value to parse: " + value);
        try {
            return Integer.parseInt(value);
        } catch(Throwable throwable) {
            return -1;
        }
    }
    @Override
    public void display() {
        Board board = Editor.get().getBoard();
        if (board.isOutside()) {
            outside.setChecked(true);
        } else {
            notOutside.setChecked(true);
        }
        startX.setText(Integer.toString(board.getStartX()));
        startY.setText(Integer.toString(board.getStartY()));
        north.setText(board.getAdjacentBoard(Direction.NORTH));
        south.setText(board.getAdjacentBoard(Direction.SOUTH));
        east.setText(board.getAdjacentBoard(Direction.EAST));
        west.setText(board.getAdjacentBoard(Direction.WEST));
        up.setText(board.getAdjacentBoard(Direction.UP));
        down.setText(board.getAdjacentBoard(Direction.DOWN));
        startInventory.setText(board.getStartInventory());
        music.setText(board.getMusic());
        super.display();
    }
}
