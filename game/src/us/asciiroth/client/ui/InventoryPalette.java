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

import java.util.List;

import us.asciiroth.client.core.Bag;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.PlayerBag;
import us.asciiroth.client.event.InventoryListener;
import us.asciiroth.client.util.Util;

import com.google.gwt.user.client.ui.ClickListener;
import com.google.gwt.user.client.ui.HTML;
import com.google.gwt.user.client.ui.MouseListenerAdapter;
import com.google.gwt.user.client.ui.RootPanel;
import com.google.gwt.user.client.ui.VerticalPanel;
import com.google.gwt.user.client.ui.Widget;

/**
 * Would like to rationalize this so that there's an intervening
 * list view, but that will be challenging.
 *
 */
public class InventoryPalette extends Palette implements InventoryListener {
    private static final int INV_LENGTH = 11;
    private VerticalPanel inventory;
    
    public InventoryPalette() {
        super();
        setTitle("Inventory");
        inventory = new VerticalPanel();
        inventory.setStyleName("paddingTable");
        inventory.setWidth("100%");
        setBodyWidget(inventory);
        RootPanel.get("sideViews").add(this);
    }
    public void onInventoryChanged(final PlayerBag bag) {
        inventory.clear();
        
        // It seems like this should be simpler.
        int selIndex = bag.getIndex(bag.getSelected());
        int total = bag.size();
        int start = selIndex-(INV_LENGTH/2);
        int end = start+INV_LENGTH;
        
        if (end > total) {
            start -= (end-total);
            end = total;
        }
        if (start < 0) {
            end += Math.abs(start);
            start = 0;
        }
        end = (end > total) ? total : end;
        
        List<Bag<Item>.Entry<Item>> entries = bag.asEntryList();
        for (int i=start; i < end; i++) {
            Bag<Item>.Entry<Item> entry = entries.get(i);
            HTML html = new HTML(Util.renderSymbolAndLabel(false, entry.getPiece(), entry.getCount()));
            html.setStyleName(bag.isSelected(entry) ? "selectedItem" : "notSelectedItem");
            html.addClickListener(new ClickListener() {
                public void onClick(Widget sender) {
                    // TODO: This isn't good enough because you need the offset
                    // of the panel as a whole. It if has been scrolled, it's 
                    // not showing everything from position 0
                    VerticalPanel p = (VerticalPanel)sender.getParent();
                    int pos = p.getWidgetIndex(sender);
                    bag.select(pos);
                }
            });
            html.addMouseListener(new MouseListenerAdapter() {
                @Override
                public void onMouseEnter(Widget sender) {
                    sender.addStyleName("hover");
                }
                @Override
                public void onMouseLeave(Widget sender) {
                    sender.removeStyleName("hover");
                }
            });
            inventory.add(html);
        }
    }
}
