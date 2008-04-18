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
package us.asciiroth.editor.client;

import us.asciiroth.client.Registry;
import us.asciiroth.client.core.HasColor;
import us.asciiroth.client.core.Piece;
import us.asciiroth.client.util.Util;
import us.asciiroth.editor.client.ui.InstancePalette;

import com.google.gwt.user.client.DOM;
import com.google.gwt.user.client.Timer;
import com.google.gwt.user.client.ui.ClickListener;
import com.google.gwt.user.client.ui.Composite;
import com.google.gwt.user.client.ui.FocusListener;
import com.google.gwt.user.client.ui.FocusPanel;
import com.google.gwt.user.client.ui.HTML;
import com.google.gwt.user.client.ui.HorizontalPanel;
import com.google.gwt.user.client.ui.Hyperlink;
import com.google.gwt.user.client.ui.Image;
import com.google.gwt.user.client.ui.KeyboardListener;
import com.google.gwt.user.client.ui.TextArea;
import com.google.gwt.user.client.ui.Widget;

/**
 * An editor associated to a piece instance on the board, or available for addition to the board.
 *
 */
public class InstanceEditor extends Composite implements ClickListener, FocusListener, KeyboardListener {

    private String template;
    private Piece piece;
    // This is the piece as it was last used on the board; when the editor is updated,
    // we'll take the current piece and replace every instance of the lastPainted piece
    // we find on the board.
    private Piece lastPainted;
    private HTML symbol;
    private HTML color;
    private Image status;
    private InstancePalette palette;
    private FocusPanel panel;
    private TextArea field;
    
    /**
     * Constructor.
     * @param palette
     * @param template
     */
    public InstanceEditor(final InstancePalette palette, String template) {
        this.palette = palette;
        this.template = template;
        panel = new FocusPanel();
        panel.setStyleName("n-instanceEditor");
        panel.addClickListener(this);
        createPanelContents(template);
        update();
        initWidget(panel);
    }
    
    private HorizontalPanel createPanelContents(String template) {
        HorizontalPanel hpanel = new HorizontalPanel();
        hpanel.setWidth("100%");
        panel.add(hpanel);

        // The symbol itself
        symbol = new HTML("<span style='font-family: monospace'>&#160;</span>");
        hpanel.add(symbol);
        
        color = new HTML("<span style='font-family: monospace'>&#160;</span>");
        hpanel.add(color);
        
        // status
        status = new Image("icons/bullet_delete.png");
        hpanel.add(status);
        
        field = new TextArea();
        field.setWidth("400px");
        field.setVisibleLines(1);
        field.setText(template);
        field.addFocusListener(this);
        field.addKeyboardListener(this);
        hpanel.add(field);
        
        final InstanceEditor that = this;
        Hyperlink hyperlink = new Hyperlink("Remove", "remove");
        hyperlink.addClickListener(new ClickListener() {
            public void onClick(Widget sender) {
                BoardEditor boardEditor = Editor.get().getBoardEditor();
                boardEditor.removePiece(piece);
                Editor.get().getInstancePalette().remove(that);
            }
        });
        hpanel.add(hyperlink);
        return hpanel;
    }
    
    private boolean adjusted;
    
    private void adjustHeight() {
        int h = DOM.getElementPropertyInt(field.getElement(), "scrollHeight");
        
        // Log.get().debug(Integer.toString(h));
        if (h > 0) {
            if (!adjusted) {
                h+=2;
            }
            field.setHeight(Integer.toString(h)+"px");    
        }
    }
    
    public void update() {
        String key = field.getText();
        if (key == null || key.length() == 0) {
            return;
        }
        adjustHeight();
        try {
            piece = Registry.get().getPiece(key);
            status.setUrl("icons/bullet_green.png");
            symbol.setHTML(Util.renderSymbolForInstancePalette(piece));
            if (piece instanceof HasColor) {
                color.setHTML("<span style='font-family: monospace; background-color: "+((HasColor)piece).getColor().toString()+"'>&#160;</span>");    
            }
            
            // One serious issue here is if the piece changes type completely... that's
            // not workable. So we don't update at that point.
            if (lastPainted != null && Util.getType(lastPainted) == Util.getType(piece)) {
                BoardEditor boardEditor = Editor.get().getBoardEditor();
                boardEditor.updatePiece(lastPainted, piece);
                
            }
            lastPainted = piece;
        } catch(Exception e) {
            symbol.setHTML("<span style='font-family: monospace'>&#160;</span>");
            color.setHTML("<span style='font-family: monospace'>&#160;</span>");
            status.setUrl("icons/bullet_delete.png");
        }
    }
    public void selected(boolean selected) {
        panel.setStyleName(selected ? "n-instanceEditorSelected" : "n-instanceEditor");
        if (!selected) {
            field.setHeight("20px");
        }
    }
    public Piece getPiece() {
        return piece;
    }
    public String getTemplate() {
        return template;
    }
    public String getCurrentValue() {
        return field.getText();
    }
    public void setLastPaintedPiece() {
        this.lastPainted = piece;
    }
    public void onClick(Widget sender) {
        palette.setSelectedEditor(this);
        field.setFocus(true);
    }
    public void onFocus(Widget sender) {
        palette.setSelectedEditor(this);
        field.setFocus(true);
        adjustHeight();
    }
    public void onLostFocus(Widget sender) {
        // field.setHeight("20px");
    }
    public void onKeyDown(Widget sender, char keyCode, int modifiers) {
    }
    public void onKeyPress(Widget sender, char keyCode, int modifiers) {
    }
    public void onKeyUp(Widget sender, char keyCode, int modifiers) {
        update();
    }
}
