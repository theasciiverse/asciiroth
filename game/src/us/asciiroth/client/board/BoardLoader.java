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
package us.asciiroth.client.board;

import us.asciiroth.client.core.Player;
import us.asciiroth.client.ui.BoardView;
import us.asciiroth.client.ui.Log;
import us.asciiroth.client.util.Util;

import com.google.gwt.http.client.Request;
import com.google.gwt.http.client.RequestBuilder;
import com.google.gwt.http.client.RequestCallback;
import com.google.gwt.http.client.RequestException;
import com.google.gwt.http.client.Response;
import com.google.gwt.user.client.Command;

public class BoardLoader {
    
    private BoardReader reader;
    
	public BoardLoader(BoardReader reader) {
        this.reader = reader;
	}
    public void load(final BoardView view, final Player player, final Board board, final Command command) {
        try {
            // Must be an absolute URL, or FF3b5 will not load it.
            /*
            String url = Game.get().getProfile().getLocation() + 
                player.getScenarioURL() + player.getBoardID() + ".js";
            */
            String url = player.getScenarioURL() + player.getBoardID() + ".js";
            // Log.get().debug("Loading: " + url);
            RequestBuilder builder = new RequestBuilder(RequestBuilder.GET, url);
            builder.sendRequest(null, new RequestCallback() {
                public void onError(Request request, Throwable e) {
                    Util.showError(e.getMessage());
                }
                public void onResponseReceived(Request request, Response response) {
                    reader.read(view, player, board, response.getText(), command);
                }
            });
        } catch(RequestException e) {
            Util.showError(e.getMessage());
        }       
    }
}

