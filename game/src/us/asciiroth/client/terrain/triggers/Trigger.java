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
package us.asciiroth.client.terrain.triggers;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.HasColor;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.terrain.Decorator;
import us.asciiroth.client.terrain.Wall;
import us.asciiroth.client.util.Util;

/**
 * Triggers a color event when entered without any conditions. 
 * In this sense, not a lot different than a switch, but invisible.
 * All triggers also provide the ability to message the user. All can 
 * show a message when they fire, either an inline message or a modal 
 * dialog that loads an HTML document (to tell the difference, your 
 * URL to an HTML fragment to load must end in ".html"). 
 *
 */
public class Trigger extends Decorator implements HasColor {

    private final Color color;
    private final String message;
    
    /**
     * Constructor.
     * @param terrain
     * @param color
     * @param message
     */
    public Trigger(Terrain terrain, Color color, String message) {
        super(terrain);
        this.color = color;
        this.message = message;
    }
    public Color getColor() {
        return color;
    }
    /** 
     * Get the message or URL for this trigger. Can either be the text itself 
     * (will be displayed inline) or an URL to an HTML file that will be 
     * displayed in a modal dialog.
     * 
     * @return  A message to display inline or, if the string ends in ".html", 
     *          the url to an HTML file to display in a modal dialog.
     */
    public String getMessage() {
        return message;
    }
    @Override
    public void onEnterInternal(Event event, Agent agent, Cell from, Cell to) {
        event.getBoard().trigger(color);
        // TODO: Could also just be blank: "Trigger|Red|  ".
        if (message != null && message.length() > 0) {
            if (message.endsWith(".html")) {
                Game.get().displayDialog(message);
            } else {
                // event.addMessage(to, message);
                event.addModalMessage(message);
            }
        }
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<Trigger>() {
        public Trigger create(String[] args) {
            return new Trigger(unescTerrain(args[1]), Color.byName(args[2]), args[3]);
        }
        public Trigger example() {
            return new Trigger(new Wall(), Color.STEELBLUE, "");
        }
        public String store(Trigger t) {
            return Util.format("Trigger|{0}|{1}|{2}",
                esc(t.getProxiedTerrain()), t.getColor().getName(), t.getMessage()
            );
        }
        public String template(String type) {
            return "Trigger|{terrain}|{color}|{message}";
        }
    };
}
