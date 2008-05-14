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
import us.asciiroth.client.util.Util;

import com.google.gwt.user.client.DOM;
import com.google.gwt.user.client.Window;
import com.google.gwt.user.client.ui.ClickListener;
import com.google.gwt.user.client.ui.HTML;
import com.google.gwt.user.client.ui.Hyperlink;
import com.google.gwt.user.client.ui.Label;
import com.google.gwt.user.client.ui.RootPanel;
import com.google.gwt.user.client.ui.Widget;

public class LinkBar {

    // TODO: Definitely want to externalize these off the build.properties file...
    private static String GEARS_LINK = "http://gears.google.com/?action=install&message={0}&return={1}";
    private static String GEARS_MESSAGE = "Install Gears and then restart Asciiroth; you'll be able to save your game.";
    private static String RETURN_URL = "http://purl.org/net/alxdark";
    
    public LinkBar() {
        Hyperlink saveGame = new Hyperlink("Save", "save");
        saveGame.addClickListener(new ClickListener() {
            public void onClick(Widget sender) {
                Game.get().saveGame();
            }
        });
        Hyperlink installGears = new Hyperlink("Install Google Gears to save game", "gears");
        installGears.addClickListener(new ClickListener() {
            public void onClick(Widget sender) {
                // Pauses the game included the focus behavior.
                Game.get().mainMenu();
                Window.open(
                    Util.format(GEARS_LINK, GEARS_MESSAGE, RETURN_URL),
                    "installGears", 
                    "");
            }
        });
        Hyperlink mainMenu = new Hyperlink("Game Menu", "menu");
        mainMenu.addClickListener(new ClickListener() {
            public void onClick(Widget sender) {
                Game.get().mainMenu();
            }
        });
        Hyperlink help = new Hyperlink("Help", "help");
        help.addClickListener(new ClickListener() {
            public void onClick(Widget sender) {
                Game.get().displaySystemDialog("400px", "help.html");
            }
        });
        Hyperlink about = new Hyperlink("About", "about");
        about.addClickListener(new ClickListener() {
            public void onClick(Widget sender) {
                Game.get().displaySystemDialog("400px", "about.html");
            }
        });
        Hyperlink quit = new Hyperlink("Quit", "quit");
        quit.addClickListener(new ClickListener() {
            public void onClick(Widget sender) {
                Game.get().confirmQuit();
            }
        });
        
        HTML loading = new HTML("Please Wait&hellip;");
        DOM.setElementAttribute(loading.getElement(), "id", "loading");
        
        // Create link bar
        RootPanel linkBar = RootPanel.get("linkBar");
        if (!Game.get().isTestGame()) {
            if (Game.get().getProfile().isPersistenceProvided()) {
                linkBar.add(saveGame);
            } else {
                linkBar.add(installGears);
            }
            linkBar.add(new Label(" | "));
        }
        linkBar.add(mainMenu);
        linkBar.add(new Label(" | "));
        linkBar.add(help);
        linkBar.add(new Label(" | "));
        linkBar.add(about);
        if (Game.get().getProfile().isAirProvided()) {
            linkBar.add(new Label(" | "));
            linkBar.add(quit);
        }        
        linkBar.add(new HTML(" | &copy; 2008 Alx Dark "));
        linkBar.add(loading);
    }
}
