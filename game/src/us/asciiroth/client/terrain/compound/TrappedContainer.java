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
package us.asciiroth.client.terrain.compound;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Effect;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.effects.Open;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.terrain.Crate;
import us.asciiroth.client.terrain.Decorator;
import us.asciiroth.client.util.Util;

import com.google.gwt.user.client.Command;

/**
 * A container (chest or crate) that is trapped and explodes when opened. 
 * (Currently, a poison cloud, but that will configurable). It's rather 
 * easy to avoid, if you try to avoid it, so I wonder if detect hidden 
 * is even necessary here. 
 */
public class TrappedContainer extends Decorator {

    /**
     * Container
     * @param terrain   a chest or crate
     */
    public TrappedContainer(Terrain terrain) {
        super(terrain, 0);
    }
    public Terrain proxy(Terrain terrain) {
        return new TrappedContainer(terrain);
    }
    @Override
    protected void onEnterInternal(Event event, final Player player, final Cell cell, Direction dir) {
        for (int i=0, len = cell.getEffects().size(); i < len; i++) {
            Effect effect = cell.getEffects().get(i);
            if (effect instanceof Open) {
                final Open oldOpen = (Open)effect;
                if (!(oldOpen.getCommand() instanceof TrappedOpenCommand)) {
                    TrappedOpenCommand c = 
                        new TrappedOpenCommand(player, cell, oldOpen.getCommand());
                    cell.getEffects().remove(effect);
                    cell.getEffects().add(new Open(c));
                    return;
                }
            }
        }
    }
    
    private class TrappedOpenCommand implements Command{
        private Player player;
        private Cell cell;
        private Command command;
        public TrappedOpenCommand(Player player, Cell cell, Command command) {
            this.player = player;
            this.cell = cell;
            this.command = command;
        }
        public void execute() {
            Events.get().fireMessage(cell, "A poison trap!");
            Util.poisonCloud(player, cell);
            command.execute();
        }
    }
    /** Type serializer. */
    public static final Serializer<TrappedContainer> SERIALIZER = new BaseSerializer<TrappedContainer>() {
        public TrappedContainer create(String[] args) {
            return new TrappedContainer(unescTerrain(args[1]));
        }
        public TrappedContainer example() {
            return new TrappedContainer(new Crate(null));
        }
        public String getTag() {
            return "Room Features";
        }
        public String store(TrappedContainer tc) {
            return "TrappedContainer|"+esc(tc.terrain);
        }
        public String template(String type) {
            return "TrappedContainer|{terrain}";
        }
    };
}
