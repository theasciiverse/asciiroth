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
package us.asciiroth.editor.client.ui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import us.asciiroth.client.Registry;
import us.asciiroth.client.core.Piece;
import us.asciiroth.client.ui.Palette;
import us.asciiroth.client.util.Util;
import us.asciiroth.editor.client.Editor;

import com.google.gwt.user.client.ui.ClickListener;
import com.google.gwt.user.client.ui.HTML;
import com.google.gwt.user.client.ui.RootPanel;
import com.google.gwt.user.client.ui.ScrollPanel;
import com.google.gwt.user.client.ui.VerticalPanel;
import com.google.gwt.user.client.ui.Widget;

public class TypePalette extends Palette {

    private List<String> templates;
    private VerticalPanel types;
    private HTML selectedType;
    private ClickListener listener = new ClickListener() {
        public void onClick(Widget sender) {
            if (selectedType != null) {
                selectedType.setStyleName("notSelectedItem");
            }
            selectedType = (HTML)sender;
            selectedType.setStyleName("selectedItem");
            
            int index = getIndexOfType();
            String template = (String)templates.get(index);
            Editor.get().getInstancePalette().createInstance(template);
        }
    };
    
    public TypePalette() {
        super();
        setTitle("Piece Library");
        
        ScrollPanel panel = new ScrollPanel();
        panel.setStyleName("n-typePalette");
        panel.setWidth("100%");
        panel.setHeight("250px");
        
        types = new VerticalPanel();
        types.setWidth("100%");
        types.setHeight("100%");
        
        templates = new ArrayList<String>();
        Map<String, String> map = Registry.get().getTemplates();
        List<String> keys = new ArrayList<String>();
        keys.addAll(map.keySet());
        Collections.sort(keys);
        HTML label = null;
        for (Iterator i = keys.iterator(); i.hasNext();) {
            String key = (String)i.next();
            
            Piece piece = Registry.get().getExample(key);
            String descr = Util.renderSymbolForTypePalette(piece);
            
            label = new HTML(descr);
            label.setStyleName("notSelectedItem");
            label.addClickListener(listener);
            types.add(label);
            templates.add(map.get(key));
        }
        
        panel.add(types);
        setBodyWidget(panel);
        RootPanel.get("sideViews").add(this);
    }
    
    
    private int getIndexOfType() {
        for (int i=0; i < types.getWidgetCount(); i++) {
            if (types.getWidget(i) == selectedType) {
                return i;
            }
        }
        return -1;
    }
    
}
