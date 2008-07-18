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

import com.google.gwt.user.client.ui.ClickListener;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.Widget;

public class ConfirmSaveDialog extends CenteredPopupPanel {

    private final MousyButton saveButton;
    
    public ConfirmSaveDialog() {
        super();
        addComponent(new Label("Are you sure you want to save?"));
        addComponent(new Label("You're not trapped or anything?"));
        
        saveButton = new MousyButton("5em", "Save");
        saveButton.addClickListener(new ClickListener() {
            public void onClick(Widget sender) {
                Game.get().saveGame();
            }
        });
        addButton(saveButton);
        MousyButton cancelButton = new MousyButton("5em", "Cancel");
        cancelButton.addClickListener(DialogManager.POP_LISTENER);
        addButton(cancelButton);
    }
    @Override
    public void center() {
        super.center();
        focus();
    }
    @Override
    public void focus() {
        saveButton.setFocus(true);
    }
}
