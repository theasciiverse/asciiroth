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

import com.google.gwt.user.client.DOM;
import com.google.gwt.user.client.Event;

/**
 * This is a slightly more aggressive form of message panel that
 * appears next to the player, and shows a message that the player
 * must manually dismiss, so he or she can't miss it. This is used
 * to show inline messages from triggers, for example.
 *
 */
public class CellMessageModalPanel extends CellPanel {
    
    public CellMessageModalPanel() {
        super("n-messageModal", true, true);
        setAnimationEnabled(true);
    }
    public void setMessage(String message) {
        label.setHTML(toMarkup(message));
    }
    @Override
    public void show() {
        Game.get().pauseGame();
        DOM.addEventPreview(this);
        super.show();
    }
    @Override
    public void hide() {
        DOM.removeEventPreview(this);
        super.hide();
        Game.get().continueGame();
    }
    @Override
    public boolean onEventPreview(Event event) {
        if (Event.ONKEYDOWN == DOM.eventGetType(event)) {
            int charCode = DOM.eventGetKeyCode(event);
            if (charCode == InputManager.KEY_ESC || charCode == InputManager.KEY_RETURN) {
                hide();
            }
        }
        return false;
    }
    private String toMarkup(String message) {
        return message + "<br/><small>ESC/ENTER to continue&#8230;</small>";
    }
}
