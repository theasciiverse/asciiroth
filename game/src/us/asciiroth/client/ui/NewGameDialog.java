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

import java.util.Iterator;

import us.asciiroth.client.core.Game;

import com.google.gwt.i18n.client.Dictionary;
import com.google.gwt.user.client.ui.ClickListener;
import com.google.gwt.user.client.ui.KeyboardListenerAdapter;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.ListBox;
import com.google.gwt.user.client.ui.TextBox;
import com.google.gwt.user.client.ui.Widget;

public class NewGameDialog extends CenteredPopupPanel {
    
    private final TextBox name;
    private final Label noNameError;
    private final Label nameTakenError;
    
    public NewGameDialog() {
        super();
        
        Dictionary dict = Dictionary.getDictionary("scenarios");

        final NewGameDialog that = this;
        
        addComponent(new Label("Your name, adventurer?"));
        name = new TextBox();
        name.setWidth("200px");
        name.addKeyboardListener(new KeyboardListenerAdapter() {
            @Override
            public void onKeyUp(Widget sender, char keyCode, int modifiers) {
                noNameError.setVisible(false);
                nameTakenError.setVisible(false);
            }
        });
        addComponent(name);
        
        noNameError = new Label("Please enter a name.");
        noNameError.setStyleName("n-error");
        noNameError.setVisible(false);
        addComponent(noNameError);
        
        nameTakenError = new Label("That name is already being used.");
        nameTakenError.setStyleName("n-error");
        nameTakenError.setVisible(false);
        addComponent(nameTakenError);
        
        addComponent(new Label("Select a scenario"));
        final ListBox list = new ListBox(false);
        list.setVisibleItemCount(5);
        list.setWidth("200px");
        for (Iterator i = dict.keySet().iterator(); i.hasNext();) {
            String title = (String)i.next();
            String url = dict.get(title);
            list.addItem(title, url);
        }
        // There has to be at least one scenario...
        list.setItemSelected(0, true);
        addComponent(list);
        
        addButton(new MousyButton("5em", "Play", new ClickListener() {
            public void onClick(Widget sender) {
                if (name.getText() == null || name.getText().length() == 0) {
                    noNameError.setVisible(true);
                    return;
                }
                if (Game.get().getSavedGames().contains(name.getText())) {
                    nameTakenError.setVisible(true);
                    return;
                }
                that.hide();
                Game.get().newGame(
                    name.getText(), list.getValue(list.getSelectedIndex()));
            }
        }));
        addButton(new MousyButton("5em", "Cancel", new ClickListener() {
            public void onClick(Widget sender) {
                that.cancel();
            }
        }));
    }
    
    @Override
    protected void cancel() {
        hide();
        Game.get().mainMenu();
    }
    @Override
    public void display() {
        name.setText("");
        noNameError.setVisible(false);
        nameTakenError.setVisible(false);
        super.display();
        name.setFocus(true);
    }
}
