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
package us.asciiroth.client.store;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.google.gwt.user.client.Command;

/**
 * WHAT 5 local storage API, which has been implemented in Safari, and may
 * eventually be implemented in Firefox and Opera. At that point, saving 
 * games would just work. 
 */
public class HTML5Store implements Store {

    private List<String> names;
    
    public HTML5Store() {
        names = new ArrayList<String>();
        createTables();
    }
    
    private native void createTables() /*-{
        // What's that last number? Store size limit?
        $wnd.db = openDatabase("asciiroth.db", "1.0", "Asciiroth", 2000000);
        $wnd.db.transaction(function(tx) {
            tx.executeSql(  "CREATE TABLE IF NOT EXISTS player(name TEXT, playerJSON TEXT); " + 
                            "CREATE TABLE IF NOT EXISTS boards(name TEXT, boardID TEXT, boardJSON TEXT);");
        });
    }-*/;
    
    public List<String> getSavedGames() {
        names.clear();
        doGetSavedGames();
        return names;
    }
    private native void doGetSavedGames() /*-{
        $wnd.console.log("1");
        $wnd.db.transaction(function(tx) {
            tx.executeSql("SELECT name FROM player ORDER BY name;", [],
            function(tx, result) {
                $wnd.console.log("2");
                if (result && result.rows) {
                    for (var i=0, len = result.rows.length; i < len; i++) {
                        $wnd.console.log("3");
                        var name = result.rows.item(i)['name'];
                        var names = this.@us.asciiroth.client.store.HTML5Store::names;
                        names.@java.util.List::add(Ljava/lang/Object;)(name);
                        $wnd.console.log("1: " + name);
                    }
                }
            },
            function(tx, error) {
                $wnd.alert("doGetSavedGames error message");
            });
        });
    }-*/;
    
    public native void deleteGame(String name, Command callback) /*-{
        $wnd.db.transaction(function(tx) {
            tx.executeSql("DELETE FROM player WHERE name = ?; DELETE FROM boards WHERE name = ?;", 
            [name, name], 
            function(tx, result) {
                if (callback != null) {
                    callback.@com.google.gwt.user.client.Command::execute()();
                }
            },
            function(tx, error) {
                if (callback != null) {
                    callback.@com.google.gwt.user.client.Command::execute()();
                }
                // $wnd.alert("deleteGame error message:");
            });
        });
    }-*/;

    public native void loadBoard(String name, String boardID, StoreLoadCallback callback) /*-{
        $wnd.db.transaction(function (tx) {
            tx.executeSql("SELECT boardJSON FROM boards WHERE name = ? and boardID = ?;", [name, boardID],
            function(tx, result) {
                var json = null;
                if (result && result.rows) {
                    for (var i=0, len = result.rows.length; i < len; i++) {
                        json = result.rows.item(i)['boardJSON'];
                    }
                }
                callback.@us.asciiroth.client.store.StoreLoadCallback::load(Ljava/lang/String;)(json);
            },
            function(tx, error) {
                $wnd.alert("doLoadBoard error message");
            });
        });
    }-*/;

    public native void loadGame(String name, StoreLoadCallback callback) /*-{
        $wnd.console.log("a1");
        $wnd.db.transaction(function (tx) {
            $wnd.console.log("a2");
            tx.executeSql("SELECT playerJSON FROM player WHERE name = ?;", [name], 
            function(tx, result) {
                $wnd.console.log("a3");
                var json = null;
                if (result && result.rows) {
                    for (var i=0, len = result.rows.length; i < len; i++) {
                        $wnd.console.log("a4");
                        json = result.rows.item(i)['playerJSON'];
                    }
                }
                $wnd.console.log("a5");
                callback.@us.asciiroth.client.store.StoreLoadCallback::load(Ljava/lang/String;)(json);
            }, 
            function(tx, error) {
                $wnd.alert("loadGame error message");
            });
        });
    }-*/;

    public void loadScenario(StoreLoadCallback callback) {
        throw new UnsupportedOperationException("Can only load scenarios in AIR version of game");
    }

    public void saveGame(final String newName, final String currentName, final String player,
            final Map<String, String> boards, final Command callback) {

        if (!newName.equals(currentName)) {
            deleteGame(newName, new Command() {
                public void execute() {
                    // copy all existing boards under old game
                    copyBoards(currentName, newName);
                    saveIncrementalUpdate(newName, player, boards, callback);
                }
            });
        } else {
            deletePlayer(currentName);
            saveIncrementalUpdate(newName, player, boards, callback);
        }
    }
    private void saveIncrementalUpdate(String newName, String player, Map<String, String> boards, Command callback) {
        doSavePlayer(newName, player);
        for (String boardID : boards.keySet()) {
            deleteBoard(newName, boardID);
            String boardJSON = boards.get(boardID);
            doSaveBoard(newName, boardID, boardJSON);
        }
        // Here it really needs to be done outside the native methods.
        if (callback != null) {
            callback.execute();
        }
    }
    private native void copyBoards(String currentName, String newName) /*-{
        $wnd.db.transaction(function(tx) {
            tx.executeSql("INSERT INTO boards (name, boardID, boardJSON) SELECT ?, boardID, boardJSON FROM boards WHERE name = ?;",
            [newName, currentName], function(tx, result) {
            },
            function(tx, error) {
                $wnd.alert("copyBoards error message:");
            });
        });
    }-*/;
    private native void deletePlayer(String name) /*-{
        $wnd.db.transaction(function(tx) {
            tx.executeSql("DELETE FROM player WHERE name = ?;", [name],
            function(tx, result) {
            },
            function(tx, error) {
                $wnd.alert("deletePlayer error message:");
            });
        });
    }-*/;
    private native void deleteBoard(String name, String boardID) /*-{
        $wnd.db.transaction(function(tx) {
            tx.executeSql("DELETE FROM boards WHERE name = ? and boardID = ?;", [name, boardID],
            function(tx, result) {
            },
            function(tx, error) {
                $wnd.alert("deleteBoard error message:");
            });
        });
    }-*/;
    private native void doSavePlayer(String name, String playerJSON) /*-{
        $wnd.db.transaction(function(tx) {
            tx.executeSql("INSERT INTO player(name, playerJSON) VALUES (?, ?);", [name, playerJSON],
            function(tx, result) {
            },
            function(tx, error) {
                $wnd.alert("doSavePlayer error message:");
            });
        });
    }-*/;
    private native void doSaveBoard(String name, String boardID, String boardJSON) /*-{
        $wnd.db.transaction(function(tx) {
            tx.executeSql("INSERT INTO boards(name, boardID, boardJSON) VALUES (?, ?, ?);",
            [name, boardID, boardJSON],
            function(tx, result) {
            },
            function(tx, error) {
                $wnd.alert("doSaveBoard error message:");
            });
        });
    }-*/;    
}
