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

import com.google.gwt.user.client.DOM;
import com.google.gwt.user.client.Element;
import com.google.gwt.user.client.Window;
import com.google.gwt.user.client.ui.HTML;
import com.google.gwt.user.client.ui.PopupPanel;

public class CellPanel extends PopupPanel {

    protected HTML label;
    protected boolean isLeft;
    
    public CellPanel(String className, boolean autoHide, boolean modal) {
        super(autoHide, modal);
        setAnimationEnabled(false);
        label = new HTML("");
        label.setStyleName(className);
        add(label);
    }
    
    public void display(final Element td) {
        setPopupPositionAndShow(new PositionCallback() {
            public void setPosition(int offsetWidth, int offsetHeight) {
                int offset = (isLeft) ? 
                    offsetWidth : 
                    -(Integer.parseInt(DOM.getElementProperty(td, "offsetWidth"))+6);
                int left = (DOM.getAbsoluteLeft(td) - offset); 
                int top = DOM.getAbsoluteTop(td);
                
                if (left < 5) { // It gets moved back, right on top of player.
                    left = 5;
                    top -= offsetHeight;
                }
                if (left+offsetWidth > Window.getClientWidth()) {
                    left -= ((left+offsetWidth)-Window.getClientWidth()+5);
                }
                if (top+offsetHeight > Window.getClientHeight()) {
                    top -= ((top+offsetHeight)-Window.getClientHeight()+5);
                }
                setPopupPosition(left, top);
            }
        });
    }
    
}
