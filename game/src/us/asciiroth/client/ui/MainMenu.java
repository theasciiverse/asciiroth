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

/**
 * This menu is suprisingly hairy. It has to represent the following states:
 * <p>
 * 1. A browser app but without persistence (!isDesktopApp && !hasPersistence)
 * 2. A browser app with persistence (!isDesktopApp && hasPersistence)
 * 3. A desktop app (isDesktopApp)
 * 4. A test game started from the editor   (isTestGame)
 * 
 *
 */
public class MainMenu extends CenteredPopupPanel {

    private MousyButton playGame;
    private MousyButton loadGame;
    private MousyButton saveGame;
    private MousyButton newGame;
    private NewGameDialog newGameDialog;
    private LoadGameDialog loadGameDialog;
    
    private boolean isTestGame;
    private boolean isDesktopApp;
    private boolean hasPersistence;
    
    public MainMenu() {
        super();
        setAnimationEnabled(false);
        
        isTestGame = Game.get().isTestGame();
        isDesktopApp = Game.get().getProfile().isAirProvided();
        hasPersistence = Game.get().getProfile().isPersistenceProvided();
        if (!hasPersistence) {
            Log.get().debug("No persistence");
        } else {
            Log.get().debug("Persistence");
        }
        
        playGame = new MousyButton("10em", "Play", new ClickListener() {
            public void onClick(Widget sender) {
                hide();
            }
        });
        addComponent(playGame);
        
        if (hasPersistence && !isTestGame) {
            saveGame = new MousyButton("10em", "Save Game", new ClickListener() {
                public void onClick(Widget sender) {
                    hide();
                    Game.get().saveGame();
                }
            });
            addComponent(saveGame);
            loadGame = new MousyButton("10em", "Load Game", new ClickListener() {
                public void onClick(Widget sender) {
                    hide();
                    if (loadGameDialog == null) {
                        loadGameDialog = new LoadGameDialog();
                    }
                    loadGameDialog.display();
                }
            });
            addComponent(loadGame);
        }
        if (!isTestGame) {
            MousyButton newGame = new MousyButton("10em", "New Game", new ClickListener() {
                public void onClick(Widget sender) {
                    hide();
                    if (newGameDialog == null) {
                        newGameDialog = new NewGameDialog();
                    }
                    newGameDialog.display();
                }
            });
            addComponent(newGame);
        }
        addComponent(new MousyButton("10em", "About", new ClickListener() {
            public void onClick(Widget sender) {
                Game.get().displaySystemDialog("25em", "about.html");
            }
        }));
        if (isDesktopApp) {
            addComponent(new MousyButton("10em", "Quit", new ClickListener() {
                public void onClick(Widget sender) {
                    Game.get().confirmQuit();
                }
            }));
        }
    }
    @Override
    public boolean onEventPreview(Event event) {
        // Maintain the default action...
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
        if (hasPersistence && !isTestGame) {
            if (loadGame == null) {
                throw new RuntimeException("loadGame is null");
            }
            loadGame.setFocus(true);
        } else if (inProgress || isTestGame) {
            if (playGame == null) {
                throw new RuntimeException("loadGame is null");
            }
            playGame.setFocus(true);
        } else {
            if (newGame == null) {
                throw new RuntimeException("loadGame is null");
            }
            newGame.setFocus(true);
        }
    }
}
