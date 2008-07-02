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
import com.google.gwt.user.client.ui.RootPanel;
import com.google.gwt.user.client.ui.SimplePanel;

/**
 * Browsers are finicky about the symbols they will render, and they vary
 * between releases and between operating systems. This panel is used to 
 * establish if a given entity can be rendered. It does this by measuring 
 * the width of a Unicode code point that is known to not render in any 
 * browser, forcing the browser to produce its "unknown character" symbol. 
 * It then uses this width to compare to any other character; if the 
 * widths are different, it can be assumed the symbol is rendering correctly.
 * <p>
 * Except it doesn't work in Opera.
 * <p>
 * In Opera, the unknown symbols actually vary in size, so this isn't working
 * reliably. FishPool is still a square.  
 * <p>
 * Now I just have to say: what the fuck is up with Opera. That browser just
 * drips self-righteousness in everything it does. It's like a fundamentalist, 
 * assured of its own correctness, and fuck all if it's actually broken relative
 * to the behavior of every other browser. I'm being reminded why I never spend
 * time trying to get stuff working in that browser.
 */
public class EntityTester extends SimplePanel {

    private static EntityTester instance = new EntityTester();
    public static EntityTester get() {
        return instance;
    }
    
    private int unknownWidth;
    
    private EntityTester() {
        setElement(DOM.createSpan());
        RootPanel.get().add(this);
        getElement().setId("entityTester");
        getElement().setInnerHTML("&#9085;");
        unknownWidth = this.getOffsetWidth();
    }
    
    public String getRenderableEntity(String entity, String fallback) {
        getElement().setInnerHTML(entity);
        int currentWidth = this.getOffsetWidth();
        if (currentWidth == unknownWidth) {
            // Log.get().debug("unknownWidth is",Integer.toString(unknownWidth),entity,"cannot be rendered, falling back to",fallback);
            return fallback;
        }
        // Log.get().debug("unknownWidth is",Integer.toString(unknownWidth),entity,"width is",Integer.toString(currentWidth));
        return entity;
    }
    
}
