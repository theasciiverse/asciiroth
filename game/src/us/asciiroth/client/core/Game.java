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
package us.asciiroth.client.core;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import us.asciiroth.client.agents.AgentUtils;
import us.asciiroth.client.agents.Targeting;
import us.asciiroth.client.board.Board;
import us.asciiroth.client.board.BoardLoader;
import us.asciiroth.client.board.BoardReader;
import us.asciiroth.client.board.BoardWriter;
import us.asciiroth.client.board.Cell;
import us.asciiroth.client.effects.Hit;
import us.asciiroth.client.effects.InFlightItem;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.items.Ammunition;
import us.asciiroth.client.store.AirStore;
import us.asciiroth.client.store.GearsStore;
import us.asciiroth.client.store.MemoryStore;
import us.asciiroth.client.store.Store;
import us.asciiroth.client.store.StoreLoadCallback;
import us.asciiroth.client.ui.BoardView;
import us.asciiroth.client.ui.CellInfoPanel;
import us.asciiroth.client.ui.ConfirmQuitDialog;
import us.asciiroth.client.ui.GameOverDialog;
import us.asciiroth.client.ui.HTMLDialog;
import us.asciiroth.client.ui.InputManager;
import us.asciiroth.client.ui.InventoryPalette;
import us.asciiroth.client.ui.LinkBar;
import us.asciiroth.client.ui.Log;
import us.asciiroth.client.ui.MainMenu;
import us.asciiroth.client.ui.PlayerPalette;
import us.asciiroth.client.util.Profile;
import us.asciiroth.client.util.Util;

import com.google.gwt.user.client.Command;
import com.google.gwt.user.client.DOM;
import com.google.gwt.user.client.Element;
import com.google.gwt.user.client.Timer;

/**
 * Central controller for the game. 
 *
 */
public class Game implements HasBoard {
    
    private static Game instance = new Game();
    public static Game get() {
        return instance;
    }
    
    // Model
    private Board board;
    private Player player;
    
    // Controller
    private InputManager inputManager;
    private AnimationManager animator;

    // Views
    private boolean gameInProgress;
    private int pauseCalls = 0;
    private BoardView boardView;
    private GameOverDialog gameOverDialog;
    private HTMLDialog messageDialog;
    private ConfirmQuitDialog confirmQuitDialog;
    private MainMenu mainMenu;
    private Element layout;
    
    // IO
    // Yeow. That's a lot of readers/writers. Encapsulate? Combine?
    private Profile profile;
    private BoardReader boardReader;
    private BoardWriter boardWriter;
    private BoardLoader boardLoader;
    private PlayerReader playerReader;
    private PlayerWriter playerWriter;
    private Store store;
    
    private static final Command SHOW_LAYOUT_AND_LAND = new Command() {
        public void execute() {
            Element layout = DOM.getElementById("layout");
            DOM.setStyleAttribute(layout, "visibility", "visible");
            Element loading = DOM.getElementById("loading");
            DOM.setStyleAttribute(loading, "visibility", "hidden");
            Game.get().land();
        }
    };
    
    private static final Command LAND_ONLY = new Command() {
        public void execute() {
            Element loading = DOM.getElementById("loading");
            DOM.setStyleAttribute(loading, "visibility", "hidden");
            Game.get().land();
        }
    };
    
    private static final Command HIDE_LOAD_INDICATOR = new Command() {
        public void execute() {
            DOM.setStyleAttribute(DOM.getElementById("loading"), "visibility", "hidden");
        }
    };

    /**
     * Because this is a singleton and functions a lot like a function library,
     * and the UI is fired directly from the model components, there's a lot
     * of danger of the editor eventually calling Game.get() (to show an error
     * for example). That's safe, but not if it leads to the side-effect of 
     * initializing other components. So initialization is done in an init() 
     * method that is only called from the Launch class of the game module, 
     * not the editor module. It's the downside of the otherwise easy approach
     * of having one massive controller for the whole game.
     *
     */
    private Game() {
        layout = DOM.getElementById("layout");
    }
    
    public void init() {
        profile = new Profile();
        
        if (profile.isAirProvided()) {
            Log.get().debug("Using Adobe AIR store");
            store = new AirStore();            
        } else if (profile.isGearsProvided()) {
            Log.get().debug("Using Google Gears store");
            store = new GearsStore();
        } else {
            Log.get().debug("Using temporary in-memory store");
            store = new MemoryStore();
        }
        
        new LinkBar();

        inputManager = new InputManager();
        Events.get().addGameListener(inputManager);
        animator = new AnimationManager();
        Events.get().addGameListener(animator);
        
        PlayerPalette playerPalette = new PlayerPalette();
        Events.get().addPlayerListener(playerPalette);
        Events.get().addFlagsListener(playerPalette);
        Events.get().addInventoryListener(new InventoryPalette());
        
        boardView = new BoardView(this);
        boardView.addMouseCellListener(new CellInfoPanel());
        Events.get().addCellListener(boardView);
        Events.get().addMessageListener(new MessageManager(this));
        
        boardReader = new BoardReader();
        boardWriter = new BoardWriter();
        boardLoader = new BoardLoader(boardReader);
        playerReader = new PlayerReader();
        playerWriter = new PlayerWriter();
    }
    
    /**
     * Is this game a test run from the map editor? If so, many options
     * are disabled to discourage "cheating" in this manner.
     * @return      true if the game was opened from within the map editor.
     */
    public boolean isTestGame() {
        return (profile.getTestScenarioURL() != null || profile.getTestBoardID() != null);
    }
    public boolean isGamePaused() {
        return (pauseCalls >0);
    }
    public boolean isGameInProgress() {
        return gameInProgress;
    }
    public native void quitApplication() /*-{
        $wnd.close();
    }-*/;
    
    
    /* --------------------------------------------------------------------- */
    /* Accessors (I hate these, but it's simple) */
    /* --------------------------------------------------------------------- */

    // There are now 3 references to this that I can't get rid of. 
    public Board getBoard() {
        return board;
    }
    public Profile getProfile() {
        return profile;
    }
    public Event createEvent(Direction direction, boolean forPlayer) {
        return new Event(player, board, direction, forPlayer);
    }
    
    /* --------------------------------------------------------------------- */
    /* Game start/stop/save. If feels pretty darn messy.
    /* --------------------------------------------------------------------- */
    
    public void continueGame() {
        pauseCalls--;
        if (pauseCalls == 0) {
            Util.setOpacity(layout, 1.0);
            Events.get().fireGameResumed();
        }
    }
    public void pauseGame() {
        if (pauseCalls == 0) {
            Util.setOpacity(layout, 0.6);
            Events.get().fireGamePaused();
        }
        pauseCalls++;
    }
    
    public void mainMenu() {
        if (mainMenu == null) {
            mainMenu = new MainMenu();    
        }
        mainMenu.display();
    }
    public void testGame() {
        // Becaus the game has not yet been paused, continueGame() will not fire this
        // event. We need to fire it directly.
        Events.get().fireGameResumed();
        gameInProgress = true;
        player = new Player(inputManager);
        player.setName("Test Player");
        player.setScenarioURL("file:///"+profile.getTestScenarioURL());
        player.setBoardID(profile.getTestBoardID());
        player.setStartXY(-1, -1);
        Events.get().firePlayerChanged(player);
        Events.get().fireInventoryChanged(player.getBag());
        loadBoard(player, SHOW_LAYOUT_AND_LAND);
    }
    public void newGame(String name, String scenarioUrl) {
        gameInProgress = true;
        player = new Player(inputManager);
        player.setName(name);
        player.setScenarioURL(scenarioUrl);
        player.setBoardID("start");
        player.setStartXY(-1, -1);
        Events.get().firePlayerChanged(player);
        Events.get().fireInventoryChanged(player.getBag());

        loadBoard(player, SHOW_LAYOUT_AND_LAND);
    }
    public void saveGame() {
        saveGame(HIDE_LOAD_INDICATOR);
    }
    
    public void saveGame(final Command callback) {
        if (callback == null) {
            throw new RuntimeException("saveGame called with null callback");
        }
        DOM.setStyleAttribute(DOM.getElementById("loading"), "visibility", "visible");
        
        // See Board.hasNonAmmunitionFliers() for details.
        Timer timer = new Timer() {
            @Override
            public void run() {
                if (!board.hasNonTransientEffect()) {
                    this.cancel();
                    
                    // Save current board, all unsaved boards, and the player's state.
                    Map<String, String> boards = new HashMap<String, String>();
                    boards.put(player.getBoardID(), boardWriter.write(board, true));
                    boards.putAll(player.getUnsavedMaps());
                    
                    // I don't believe that we need to use a callback to continue... although it
                    // may be necessary.
                    Cell current = board.getCurrentCell();
                    String playerJSON = playerWriter.write(player, current.getX(), current.getY());
                    store.saveGame(player.getName(), playerJSON, boards, callback);
                    player.getUnsavedMaps().clear();
                }
            }
        };
        timer.scheduleRepeating(100);
    }
    public void loadGame(String name) {
        DOM.setStyleAttribute(DOM.getElementById("loading"), "visibility", "visible");
        store.loadGame(name, new StoreLoadCallback() {
            public void load(String json) {
                gameInProgress = true;
                player = playerReader.read(inputManager, json);
                
                Events.get().firePlayerChanged(player);
                Events.get().fireInventoryChanged(player.getBag());
                loadBoard(player, SHOW_LAYOUT_AND_LAND);
            }
        });
    }
    public void loadBoard(final Player player, final Command command) {
        DOM.setStyleAttribute(DOM.getElementById("loading"), "visibility", "visible");
        board = new Board();
        String unsavedMap = (String)player.getUnsavedMaps().get(player.getBoardID());
        if (unsavedMap != null) {
            Log.get().debug(player.getBoardID() + " unsaved, retrieved from memory");
            boardReader.read(boardView, player, board, unsavedMap, command);
        } else {
            store.loadBoard(player.getName(), player.getBoardID(), new StoreLoadCallback() {
                public void load(String json) {
                    if (json != null) {
                        Log.get().debug(player.getBoardID() + " retrieved from DB");
                        boardReader.read(boardView, player, board, json, command);
                    } else {
                        Log.get().debug(player.getBoardID() + " never visited, retrieved from disk");
                        boardLoader.load(boardView, player, board, command);
                    }
                }
            });
        }
    }
    public void deleteGame(String name, Command callback) {
        store.deleteGame(name, callback);
    }
    public List<String> getSavedGames() {
        return store.getSavedGames();
    }
    public void gameOver(String url) {
        gameInProgress = false;
        if (url == null) {
            url = "dead.html";
        }
        if (gameOverDialog == null) {
            gameOverDialog = new GameOverDialog();
            gameOverDialog.setWidth("300px");
        }
        gameOverDialog.displayHTML(url);        
    }
    public void confirmQuit() {
        if (gameInProgress && !isTestGame()) {
            if (confirmQuitDialog == null) {
                confirmQuitDialog = new ConfirmQuitDialog();
            }
            confirmQuitDialog.display();
        } else {
            quitApplication();
        }            
    }
    /**
     * Display an HTML file in the modal dialog. Does not adjust for the
     * URL of the scenario; used for help, about and similar dialogs.
     * 
     * @param width
     * @param url
     */
    public void displaySystemDialog(String width, String url) {
        if (messageDialog == null) {
            messageDialog = new HTMLDialog();
        }
        messageDialog.setWidth(width);
        messageDialog.displayHTML(url);
    }
    /**
     * Used to display HTML in a modal dialog that comes from a specific
     * scenario, and so is adjusted to the scenario base URL. 
     * 
     * @param url
     */
    public void displayDialog(String url) {
        displaySystemDialog("300px", player.getScenarioURL()+url);
    }
    
    /* --------------------------------------------------------------------- */
    /* In-game actions
    /* --------------------------------------------------------------------- */
    
    public Event setToShoot() {
        Event event = createEvent(null, true);
        event.addMessage(board.getCurrentCell(), "Throw in what direction?");
        return event;
    }
    
    public void shootItem(Cell agentLoc, Agent agent, Item item, Targeting targeting) {
        Direction found = AgentUtils.fastDirectionToPlayer(
            agentLoc, agentLoc.getBoard().getCurrentCell(), targeting);
        if (found != null) {
            Event event = createEvent(found, (player == agent));
            shootItem(event, agentLoc, item, agent, 100);
        }
    }
    public void shootItem(Event event, Cell cell, Item item, Agent originator) {
        shootItem(event, cell, item, originator, 100);
    }
    public void shootItem(Event event, Cell cell, Item item, Agent originator, int squares) {
        InFlightItem flier = new InFlightItem(item, event.getDirection(), originator, squares);
        cell.getTerrain().onFlyOver(event, cell, flier);
        if (!event.isCancelled()) {
            cell.getEffects().addInFlightItem(flier);
        }
        event.cancel();
    }
    
    public Event throwItem(Direction direction) {
        return throwItem(direction, 100);
    }
    
    // Currently nothing directly uses this, but it's on my plate to consider limiting
    // how far the player can throw things. But that might happen within this method.
    public Event throwItem(Direction direction, int squares) {
        Event event = createEvent(direction, true);
        Item item = player.getBag().getSelected();
        if (item == PlayerBag.EMPTY_HANDED) {
            return event;
        }
        Cell current = board.getCurrentCell();
        InFlightItem flier = new InFlightItem(item, event.getDirection(), player, squares);
        current.getTerrain().onFlyOver(event, current, flier);
        if (event.isCancelled()) {
            return event;
        }
        item.onThrow(event, current);
        if (event.isCancelled()) {
            return event;
        }
        player.getBag().remove(item);
        item.onDeselect(event, current);
        current.getEffects().addInFlightItem(flier);
        return event;
    }
    
    public Event fireItem(Direction direction) {
        Event event = createEvent(direction, true);
        Item item = player.getBag().getSelected();
        Cell current = board.getCurrentCell();
        Ammunition ammo = item.onFire();
        if (ammo != null) {
            shootItem(event, current, (Item)ammo, event.getPlayer());            
        }
        return event;
    }
    
    public void agentMove(Cell agentLoc, Agent agent, Targeting targeting) {
        Direction direction = AgentUtils.findPathToTarget(agentLoc, agent, targeting);
        if (direction != null) {
            Event event = createEvent(direction, false);
            agentMove(event, agentLoc, agent);
        }
    }
    
    public void agentMove(Event event, Cell agentLoc, Agent agent) {
        Cell next = agentLoc.getAdjacentCell(event.getDirection());
        agentLoc.getTerrain().onExit(event, agent, agentLoc, next);
        if (event.isCancelled()) {
            return;
        }
        if (next == null) {
            // Agents can't cross map boundaries. 
            event.cancel();
            return;
        }
        next.getTerrain().onEnter(event, agent, agentLoc, next);
        if (event.isCancelled()) {
            return;
        }
        // Creating a reference to this agent is necessary when the player
        // dies in the course of all this, or an NPE is thrown.
        Agent nextAgent = next.getAgent();
        if (nextAgent != null) {
            if (nextAgent == player) {
                agent.onHit(event, next, nextAgent);    
            }
            nextAgent.onHitBy(event, agentLoc, agent);
            if (event.isCancelled()) {
                return;
            }
        }
        agentLoc.moveAgentTo(next, agentLoc.getAgent());
    }
    /**
     * This fires a terrain enter event to generate any trigger or item 
     * messages for the square once a board is loaded and everything is 
     * in place.  
     */
    public void land() {
        Events.get().fireHideMessages();
        Cell current = board.getCurrentCell();
        if (current != null) { // which is the case when using the map editor...
            Event event = Game.get().createEvent(null, true);
            for (Cell adj : current.getAdjacentCells(null)) {
                adj.getTerrain().onAdjacentTo(event, current);    
            }
            current.getTerrain().onEnter(event, player, current, current);
            Events.get().fireDisplayMessages(null);
        }
    }
    public Event move(Direction direction) {
        Event event = createEvent(direction, true);
        Cell origin = board.getCurrentCell();
        Cell target = origin.getAdjacentCell(event.getDirection());
        
        origin.getTerrain().onExit(event, player, origin, target);
        if (event.isCancelled()) {
            return event;
        }
        // if they're equal, player is going up or down. onEnter, et al,
        // these are irrelevant for up/down, but the game must ensure 
        // it's always legal (e.g. can't push an agent onto stairs).
        // if (target == null || target.equals(origin)) {
        if (target == null) {
            moveOffBoard(event);
            return event;
        }
        target.getTerrain().onEnter(event, player, origin, target);
        if (event.isCancelled()) {
            return event;
        }
        if (target.getAgent() != null) {
            Agent agent = target.getAgent();
            player.onHit(event, target, agent);
            agent.onHitBy(event, target, player);
            if (event.isCancelled()) {
                return event;
            }
        }
        origin.getTerrain().onNotAdjacentTo(event, origin);
        for (Cell adj : origin.getAdjacentCells(null)) {
            adj.getTerrain().onNotAdjacentTo(event, adj);    
        }
        origin.moveAgentTo(target, player);
        target.getTerrain().onAdjacentTo(event, target);
        for (Cell adj : target.getAdjacentCells(null)) {
            adj.getTerrain().onAdjacentTo(event, adj);    
        }
        return event;
    }
    /**
     * Do not allow an agent to move due to animation, when we're in the middle
     * of figuring out if their dead or not. Or we won't successfully remove 
     * the agent from the cell (it'll be in a different cell), and it'll 
     * simultaneously die and move away. Rare but annoying. This basically 
     * means changeHealth should never be called anywhere but here, how 
     * to enforce? There's just generally this tension between the animation
     * timeline and the keyboard-triggered events, I don't have a robust solution
     * for this yet.
     *  
     * @param cell
     * @param agent
     * @param delta
     */
    public void damage(Cell cell, Agent agent, int delta) {
        // If striking the player, delta is subtracted; if striking any other 
        // agent, delta is added to the chance to hit. This keeps all numbers 
        // positive, so they are easier to use.
        
        // You cannot do this because the player, when wrapped in StandIn,
        // doesn't meet the contract.
        int value = agent.changeHealth(delta);
        if (value == 0) {
            die(cell, agent);
        }
    }
    public void die(Cell cell, Agent agent) {
        Event event = createEvent(null, agent == player);
        agent.onDie(event, cell);
        if (!event.isCancelled()) {
            cell.removeAgent(agent);
            cell.getEffects().add(new Hit(agent));
        }
    }
    public void drop(Event event, Cell cell, Item item) {
        if (item instanceof Ammunition) {
            item.onThrowEnd(event, cell);
        } else {
            // Clear cancel and test if the terrain allows a drop here, finally,
            // execute the item's onFall (which can also cause the item to disappear.
            // This gets into ammunition territory.
            event.suppressCancel();
            cell.getTerrain().onDrop(event, cell, item);
            if (!event.isCancelled()) {
                item.onThrowEnd(event, cell);
                // Ammunition lands on the ground.
                if (!event.isCancelled()) {
                    cell.getBag().add(item);
                }
            }
        }
    }
    public Event selectUp() {
        Event event = createEvent(null, true);
        Item item = player.getBag().getSelected();
        item.onDeselect(event, board.getCurrentCell());
        if (!event.isCancelled()) {
            player.getBag().selectUp();
            player.getBag().getSelected().onSelect(event, board.getCurrentCell());
        }
        return event;
    }
    public Event selectDown() {
        Event event = createEvent(null, true);
        Item item = player.getBag().getSelected();
        item.onDeselect(event, board.getCurrentCell());
        if (!event.isCancelled()) {
            player.getBag().selectDown();
            player.getBag().getSelected().onSelect(event, board.getCurrentCell());
        }
        return event;
    }
    public Event selectEmptyHanded() {
        Event event = createEvent(null, true);
        Item item = player.getBag().getSelected();
        item.onDeselect(event, board.getCurrentCell());
        if (!event.isCancelled()) {
            player.getBag().selectEmptyHanded();
            player.getBag().getSelected().onSelect(event, board.getCurrentCell());
        }
        return event;
    }
    public Event useSelectedItem() {
        Event event = createEvent(null, true);
        player.getBag().getSelected().onUse(event);
        return event;
    }
    public Event pickupItem(int index) {
        // don't currently use event but the onDrop event is 
        // analogous to this so it's likely to be implemented.
        Event event = createEvent(null, true);
        Cell cell = board.getCurrentCell();
        Item item = (Item)cell.getBag().get(index);
        if (item != null) {
            cell.getBag().remove(item);
            player.getBag().add(item);
        }
        return event;
    }
    public Event dropSelectedItem() {
        // TODO: 
        // The item dropped is not onDeselected, but the item that ends up
        // selected receives onSelected. That doesn't seem right.
        Event event = createEvent(null, true);
        Item item = player.getBag().getSelected();
        if (item == PlayerBag.EMPTY_HANDED) {
            return event;
        }
        // If item cancels the event, it is not dropped
        Cell current = board.getCurrentCell();
        item.onDrop(event, current);
        if (event.isCancelled()) {
            return event;
        }
        player.getBag().remove(item);
        item.onDeselect(event, current);
        player.getBag().getSelected().onSelect(event, current);
        
        // If terrain cancels event, it does not fall to floor. 
        current.getTerrain().onDrop(event, current, item);
        if (event.isCancelled()) {
            return event;
        }
        current.getBag().add(item);
        return event;
    }
    /**
     * Although you can drop or throw things to the point where they are not
     * listed in the menu of ten items, you can then rotate the list to see
     * each item, for the obscure case where you'd want to do that.
     */
    public void rotateItems() {
        Cell cell = board.getCurrentCell();
        Bag<Item> bag = cell.getBag();
        if (bag.size() > 1) {
            List<Bag<Item>.Entry<Item>> entries = bag.asEntryList();
            entries.add(entries.remove(0));
        }
    }
    
    /* --------------------------------------------------------------------- */
    /* Private */
    /* --------------------------------------------------------------------- */
    
    public void teleport(final String boardID, final int x, final int y) {
        Events.get().fireHideMessages();
        Timer timer = new Timer() {
            @Override
            public void run() {
                if (!board.hasNonTransientEffect()) {
                    this.cancel();
                    String json = boardWriter.write(board, true);
                    player.getUnsavedMaps().put(player.getBoardID(), json);
                    
                    player.setBoardID(boardID);
                    player.setStartXY(x, y);

                    loadBoard(player, LAND_ONLY);
                }
            }
        };
        timer.scheduleRepeating(1);
    }
    private void moveOffBoard(Event event) {
        Events.get().fireHideMessages();
        
        final Direction direction = event.getDirection();
        // Diagonals now allowed... there's no way you can tie two maps together
        // where a diagonal move won't lead you into rock, unless we preload the 
        // target map and examine it, and it isn't worth it.
        final String url = board.getAdjacentBoard(direction);
        if (direction.isDiagonal()) {
            event.cancel("You cannot move diagonally off a map");
        } else if (url == null){
            event.cancel("Currently this leads nowhere");
        } else {
            DOM.setStyleAttribute(DOM.getElementById("loading"), "visibility", "visible");
            
            // See Board.hasNonAmmunitionFliers() for details.
            Timer timer = new Timer() {
                @Override
                public void run() {
                    if (!board.hasNonTransientEffect()) {
                        this.cancel();
                        String json = boardWriter.write(board, true);
                        player.getUnsavedMaps().put(player.getBoardID(), json);
                        
                        // Now adjust player to the new anticipated board and location.
                        // Player now acts as a parameter object to the board loader/readers.
                        player.setBoardID(url);
                        int x = board.getCurrentCell().getX();
                        int y = board.getCurrentCell().getY();
                        
                        if (Direction.UP == direction || Direction.DOWN == direction) {
                            player.setStartXY(x, y);
                            loadBoard(player, LAND_ONLY);
                        } else if (Direction.NORTH == direction) {
                            player.setStartXY(x, Board.ROWS-1);
                            loadBoard(player, LAND_ONLY);
                        } else if (Direction.SOUTH == direction) {
                            player.setStartXY(x, 0);
                            loadBoard(player, LAND_ONLY);
                        } else if (Direction.EAST == direction) {
                            player.setStartXY(0, y);
                            loadBoard(player, LAND_ONLY);
                        } else if (Direction.WEST == direction) {
                            player.setStartXY(Board.COLUMNS-1, y);
                            loadBoard(player, LAND_ONLY);
                        }
                    }
                }
            };
            timer.scheduleRepeating(100);
        }
    }

    // TODO: REMOVE. This was only made accessible so boardWriter could try and deserialize
    // the board it just created to detect an issue with saving.
    public BoardView getBoardView() {
        return boardView;
    }
}
