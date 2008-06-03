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

import com.google.gwt.user.client.Event;
import com.google.gwt.user.client.ui.ClickListener;
import com.google.gwt.user.client.ui.Widget;

public class MainMenu extends CenteredPopupPanel {

    private MousyButton playGame;
    private MousyButton saveGame;
    
    private NewGameDialog newGameDialog;
    private LoadGameDialog loadGameDialog;
    
    public MainMenu() {
        super();
        setAnimationEnabled(false);

        playGame = new MousyButton("10em", "Play", new ClickListener() {
            public void onClick(Widget sender) {
                hide();
            }
        });
        addComponent(playGame);
        
        if (Game.get().getProfile().isPersistenceProvided() && !Game.get().isTestGame()) {
            saveGame = new MousyButton("10em", "Save Game", new ClickListener() {
                public void onClick(Widget sender) {
                    hide();
                    Game.get().saveGame();
                }
            });
            addComponent(saveGame);
        }
        if (!Game.get().isTestGame()) {
            addComponent(new MousyButton("10em", "New Game", new ClickListener() {
                public void onClick(Widget sender) {
                    hide();
                    if (newGameDialog == null) {
                        newGameDialog = new NewGameDialog();
                    }
                    newGameDialog.display();
                }
            }));
        }
        if (Game.get().getProfile().isPersistenceProvided() && !Game.get().isTestGame()) {
            addComponent(new MousyButton("10em", "Load Game", new ClickListener() {
                public void onClick(Widget sender) {
                    doDefault();
                }
            }));
        }
        addComponent(new MousyButton("10em", "About", new ClickListener() {
            public void onClick(Widget sender) {
                Game.get().displaySystemDialog("25em", "about.html");
            }
        }));
        if (Game.get().getProfile().isAirProvided()) {
            addComponent(new MousyButton("10em", "Quit", new ClickListener() {
                public void onClick(Widget sender) {
                    Game.get().confirmQuit();
                }
            }));
        }
    }
    @Override
    protected void doDefault() {
        if (Game.get().getProfile().isPersistenceProvided() && !Game.get().isTestGame()) {
            hide();
            if (loadGameDialog == null) {
                loadGameDialog = new LoadGameDialog();
            }
            loadGameDialog.display();
        } else {
            Game.get().confirmQuit();
        }
    }
    @Override
    public boolean onEventPreview(Event event) {
        // Maintain the default action...
        /*
        int charCode = DOM.eventGetKeyCode(event);
        if (charCode == InputManager.KEY_RETURN) {
            doDefault();
        }
        */
        // The game dialog does not dismiss if there's no game in progress.
        boolean inProgress = Game.get().isGameInProgress();
        return (inProgress) ? super.onEventPreview(event) : true;
    }
    @Override
    public void display() {
        boolean inProgress = Game.get().isGameInProgress();
        if (playGame != null) {
            playGame.setVisible(inProgress);    
        }
        if (saveGame != null) {
            saveGame.setVisible(inProgress);    
        }
        super.display();
    }
}
