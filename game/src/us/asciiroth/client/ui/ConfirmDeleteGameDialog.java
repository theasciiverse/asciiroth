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

import com.google.gwt.user.client.Command;
import com.google.gwt.user.client.ui.ClickListener;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.Widget;

public class ConfirmDeleteGameDialog extends CenteredPopupPanel {
    
    private final String gameName;
    private final LoadGameDialog dialog;
    
    public ConfirmDeleteGameDialog(final LoadGameDialog dialog, final String gameName) {
        super();
        this.gameName = gameName;
        this.dialog = dialog;
        
        addComponent(new Label("Really delete this game?"));
        
        MousyButton deleteButton = new MousyButton("5em", "Delete");
        deleteButton.addClickListener(new ClickListener() {
            public void onClick(Widget sender) {
                doDefault();
            }
        });
        addButton(deleteButton);
        
        MousyButton cancelButton = new MousyButton("5em", "Cancel");
        cancelButton.addClickListener(new ClickListener() {
            public void onClick(Widget sender) {
                cancel();
            }
        });
        addButton(cancelButton);
    }
    
    @Override
    protected void doDefault() {
        Game.get().deleteGame(gameName, new Command() {
            public void execute() {
                dialog.updateSavedGamesList();
                hide();
            }
        });
    }

}
