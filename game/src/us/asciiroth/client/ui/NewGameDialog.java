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

import static com.google.gwt.user.client.ui.HasVerticalAlignment.ALIGN_TOP;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.scenario.JsArray;
import us.asciiroth.client.scenario.Scenario;

import com.google.gwt.dom.client.DivElement;
import com.google.gwt.dom.client.Document;
import com.google.gwt.user.client.ui.ChangeListener;
import com.google.gwt.user.client.ui.ClickListener;
import com.google.gwt.user.client.ui.Grid;
import com.google.gwt.user.client.ui.KeyboardListenerAdapter;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.ListBox;
import com.google.gwt.user.client.ui.TextBox;
import com.google.gwt.user.client.ui.Widget;

public class NewGameDialog extends CenteredPopupPanel implements ChangeListener {
    
    private final TextBox name;
    private final Label error;
    private final ListBox list;
    private final DivElement details;
    JsArray<Scenario> scenarios;
    
    public NewGameDialog() {
        super();
        scenarios = Scenario.getScenarios();
        
        Grid grid = new Grid(4,2);
        
        grid.setText(0, 0, "Your name, adventurer?");
        
        name = new TextBox();
        name.setWidth("200px");
        name.addKeyboardListener(new KeyboardListenerAdapter() {
            @Override
            public void onKeyUp(Widget sender, char keyCode, int modifiers) {
                error.setVisible(false);
            }
        });
        grid.setWidget(1, 0, name);
        
        error = new Label("Please enter a name.");
        error.setStyleName("n-error");
        error.setVisible(false);
        grid.setWidget(1, 1, error);
        
        grid.setText(2, 0, "Select a scenario");
        
        list = new ListBox(false);
        list.setVisibleItemCount(5);
        list.setWidth("200px");
        list.setHeight("170px");
        for (int i=0; i < scenarios.size(); i++) {
            Scenario scenario = scenarios.get(i);
            list.addItem(scenario.name(), scenario.url());
        }
        list.addChangeListener(this);
        // There has to be at least one scenario...
        list.setItemSelected(0, true);
        
        grid.setWidget(3, 0, list);
        
        details = Document.get().createDivElement();
        details.setClassName("n-details");
        grid.getCellFormatter().setVerticalAlignment(0, 1, ALIGN_TOP);
        grid.getCellFormatter().getElement(3,1).appendChild(details);
        
        addComponent(grid);
        onChange(list);
        
        addButton(new MousyButton("5em", "Play", new ClickListener() {
            public void onClick(Widget sender) {
                play();
            }
        }));
        addButton(new MousyButton("5em", "Cancel", new ClickListener() {
            public void onClick(Widget sender) {
                cancel();
            }
        }));
    }
    public void onChange(Widget sender) {
        ListBox list = (ListBox)sender;
        Scenario scenario = scenarios.get( list.getSelectedIndex() );

        details.setInnerHTML("");
        
        DivElement div = Document.get().createDivElement();
        div.setInnerText(scenario.name());
        div.setClassName("n-name");
        details.appendChild(div);

        div = Document.get().createDivElement();
        div.setInnerText("by " + scenario.creator());
        div.setClassName("n-creator");
        details.appendChild(div);
        
        div = Document.get().createDivElement();
        div.setInnerText(scenario.description());
        div.setClassName("n-description");
        details.appendChild(div);
    }
    protected void play() {
        if (name.getText() == null || name.getText().length() == 0) {
            error.setText("Please enter a name.");
            error.setVisible(true);
            return;
        }
        if (Game.get().getSavedGames().contains(name.getText())) {
            error.setText("That name is aleady taken.");
            error.setVisible(true);
            return;
        }
        hide();
        Game.get().newGame(
            name.getText(), list.getValue(list.getSelectedIndex()));
    }
    @Override
    protected void cancel() {
        hide();
        Game.get().mainMenu();
    }
    @Override
    public void display() {
        name.setText("");
        error.setVisible(false);
        super.display();
        name.setFocus(true);
    }
}
