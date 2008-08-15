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


import us.asciiroth.client.core.Game;

import com.google.gwt.user.client.ui.KeyboardListenerAdapter;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.ListBox;
import com.google.gwt.user.client.ui.TextBox;
import com.google.gwt.user.client.ui.Widget;

public class SaveGameDialog extends GameListingDialog {
    
    private TextBox name;
    private Label error;
    
    public SaveGameDialog() {
        super("Save");
    }
    @Override
    protected void createDialog() {
        addComponent(new Label("Save game as"));
        name = new TextBox();
        name.setWidth("230px");
        name.addKeyboardListener(new KeyboardListenerAdapter() {
            @Override
            public void onKeyUp(Widget sender, char keyCode, int modifiers) {
                error.setVisible(false);
            }
        });
        addComponent(name);
        
        error = new Label("Please enter a name.");
        error.setStyleName("n-error");
        error.setVisible(false);
        addComponent(error);
        
        addComponent(new Label("Saved games"));
    }
    @Override
    public void onChange(Widget sender) {
        ListBox list = (ListBox)sender;
        // Not sure why this gets fired before name is initialized, I
        // don't see it being manipulated...
        if (list.getItemCount() > 0) {
            name.setText(list.getItemText(list.getSelectedIndex()));    
        }
    }
    @Override
    public void onClick(Widget sender) {
        if (name.getText() == null || name.getText().length() == 0) {
            error.setText("Please enter a name.");
            error.setVisible(true);
            return;
        }
        if (Game.get().getSavedGames().contains(name.getText())) {
            ConfirmSaveDialog confirm = new ConfirmSaveDialog(name.getText());
            DialogManager.get().push(confirm);
        } else {
            Game.get().getPlayer().setName(name.getText());
            DialogManager.get().popAll();
            Game.get().saveGame();
        }
    }
    @Override
    public void center() {
        updateSavedGamesList();
        name.setText(Game.get().getPlayer().getName());
        error.setVisible(false);
        super.center();
    }
    @Override
    public void focus() {
        primary.setFocus(true);
    }
}
