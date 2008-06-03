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

import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Player;

import com.google.gwt.user.client.ui.ClickListener;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.ListBox;
import com.google.gwt.user.client.ui.Widget;

public class LoadGameDialog extends CenteredPopupPanel {

    private ListBox list;
    
    public LoadGameDialog() {
        super();
        final LoadGameDialog that = this;
        
        addComponent(new Label("Select a game to load"));
        
        list = new ListBox(false);
        list.setVisibleItemCount(5);
        list.setWidth("200px");
        addComponent(list);
        
        addButton(new MousyButton("5em", "Play", new ClickListener() {
            public void onClick(Widget sender) {
                doDefault();
            }
        }));
        addButton(new MousyButton("5em", "Delete", new ClickListener() {
            public void onClick(Widget sender) {
                int index = list.getSelectedIndex();
                if (index != -1) {
                    ConfirmDeleteGameDialog confirmDelete = 
                        new ConfirmDeleteGameDialog(that, list.getItemText(index));
                    confirmDelete.display();
                }
            }
        }));
        addButton(new MousyButton("5em", "Cancel", new ClickListener() {
            public void onClick(Widget sender) {
                that.cancel();
            }
        }));
    }
    @Override
    protected void doDefault() {
        int index = list.getSelectedIndex();
        if (index != -1) {
            hide();
            Game.get().loadGame(list.getItemText(index));
        }
    }
    @Override
    protected void cancel() {
        hide();
        Game.get().mainMenu();
    }
    @Override
    public void display() {
        updateSavedGamesList();
        super.display();
    }
    
    public void updateSavedGamesList() {
        // Hack!
        Event event = Game.get().createEvent();
        Player player = event.getPlayer();
        list.clear();
        List<String> games = Game.get().getSavedGames();
        for (int i=0; i < games.size(); i++) {
            String game = games.get(i);
            list.addItem(game);
            if (player != null && player.getName().equals(game)) {
                list.setItemSelected(i, true);
            }
        }
        // Don't try and set to 0 unless there's at least one game.
        if (list.getSelectedIndex() == -1 && !games.isEmpty()) {
            list.setItemSelected(0, true);
        }
    }
}
