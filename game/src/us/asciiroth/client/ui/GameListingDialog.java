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

import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Player;

import com.google.gwt.user.client.ui.Button;
import com.google.gwt.user.client.ui.ChangeListener;
import com.google.gwt.user.client.ui.ClickListener;
import com.google.gwt.user.client.ui.ListBox;
import com.google.gwt.user.client.ui.Widget;

/**
 * Base class for load and save game dialogs, both of which allow you 
 * to browse saved games and delete them.
 */
public abstract class GameListingDialog extends CenteredPopupPanel {

    protected final ListBox list;
    protected final Button primary;

    public GameListingDialog(String primaryAction) {
        super();
        createDialog();
        list = new ListBox(false);
        list.setVisibleItemCount(5);
        list.setWidth("230px");
        list.setHeight("170px");
        list.addChangeListener(new ChangeListener() {
            public void onChange(Widget sender) { onListUpdated(); }
        });
        list.addClickListener(new ClickListener() {
            public void onClick(Widget sender) { onListUpdated(); }
        });
        addComponent(list);
        updateSavedGamesList();
        primary = addButton(primaryAction, new ClickListener() {
            public void onClick(Widget sender) { onPrimaryAction(); }
        });
        addButton("Delete", new ClickListener() {
            public void onClick(Widget sender) { deleteGame(); }
        });
        addCancelButton();
    }
    
    protected abstract void createDialog();
    
    public void onListUpdated() {};
    
    public void onPrimaryAction() {};
    
    protected void deleteGame() {
        int index = list.getSelectedIndex();
        if (index != -1) {
            ConfirmDeleteGameDialog confirmDelete = 
                new ConfirmDeleteGameDialog(this, list.getItemText(index));
            DialogManager.get().push(confirmDelete);
        }
    }
    protected void updateSavedGamesList() {
        Player player = Game.get().getPlayer();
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
        onListUpdated();
    }


}