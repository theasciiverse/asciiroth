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

public class ConfirmQuitDialog extends CenteredPopupPanel {

    public ConfirmQuitDialog() {
        super();
        final ConfirmQuitDialog that = this;
        
        addComponent(new Label("Save before quitting?"));
        
        MousyButton saveButton = new MousyButton("5em", "Save");
        saveButton.addClickListener(new ClickListener() {
            public void onClick(Widget sender) {
                Game.get().saveGame(new Command() {
                    public void execute() {
                        Game.get().quitApplication();
                    }
                });
            }
        });
        addButton(saveButton);
        
        MousyButton quitButton = new MousyButton("5em", "Quit");
        quitButton.addClickListener(new ClickListener() {
            public void onClick(Widget sender) {
                Game.get().quitApplication();
            }
        });
        addButton(quitButton);
        
        MousyButton cancelButton = new MousyButton("5em", "Cancel");
        cancelButton.addClickListener(new ClickListener() {
            public void onClick(Widget sender) {
                that.cancel();
            }
        });
        addButton(cancelButton);
    }
}
