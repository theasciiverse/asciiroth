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
import com.google.gwt.user.client.Window;
import com.google.gwt.user.client.ui.HorizontalPanel;
import com.google.gwt.user.client.ui.PopupPanel;
import com.google.gwt.user.client.ui.VerticalPanel;
import com.google.gwt.user.client.ui.Widget;

/**
 * Support for centering dialogs (they are all centered in this game).
 * The subclasses and the dialog design generally is rather complicated, 
 * hideous, and delicate. You change something over there, something breaks
 * over here. But it's not like I want to extend what I've got so I'm 
 * just going to leave it alone for the moment.
 *
 */
public abstract class CenteredPopupPanel extends PopupPanel {

    private HorizontalPanel hpanel;
    private VerticalPanel panel;
    
    protected CenteredPopupPanel() {
        super(false, true);
        setStyleName("n-dialog");
        panel = new VerticalPanel();
        panel.setSpacing(0);
        add(panel);
    }
    protected void addComponent(Widget w) {
        panel.add(w);
    }
    /**
     * Add a button to the dialog. You should add these last, after
     * you add them, adding other components will put them after the
     * buttons, which isn't what you want.
     * @param w
     */
    protected void addButton(Widget w) {
        if (hpanel == null) {
            hpanel = new HorizontalPanel();
            panel.add(hpanel);
        }
        hpanel.add(w);
    }
    public void display() {
        Game.get().pauseGame();
        DOM.addEventPreview(this);
        displayInternal();
    }
    @Override
    public void hide() {
        super.hide();
        DOM.removeEventPreview(this);
        Game.get().continueGame();
    }
    @Override
    public boolean onEventPreview(Event event) {
        if (Event.ONKEYDOWN == DOM.eventGetType(event)) {
            int charCode = DOM.eventGetKeyCode(event);
            if (charCode == InputManager.KEY_ESC) {
                cancel();
                return false;
            } else if (charCode == InputManager.KEY_RETURN) {
                doDefault();
                return false;
            }
        }
        return true;
    }
    
    protected abstract void doDefault();
    
    protected void cancel() {
        hide();
    }
    
    protected void displayInternal() {
        setPopupPositionAndShow(new PopupPanel.PositionCallback() {
            public void setPosition(int offsetWidth, int offsetHeight) {
                int left = (Window.getClientWidth() - offsetWidth) / 2;
                int top = (Window.getClientHeight() - offsetHeight) / 2;
                setPopupPosition(left, top);
            }
        });
    }
}
