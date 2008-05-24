package us.asciiroth.client.terrain;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.State;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.effects.Fade;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.util.Util;

import com.google.gwt.user.client.Command;

/**
 * This is a special transporter that has complicated activation requirements (exactly
 * for Euclidean Engines need to be activated on the board before this transporter will
 * switch from the off to the on state, and allow the player to transport).
 */
public class EuclideanTransporter extends AbstractTerrain implements Animated {

    private static final Symbol[] SYMBOLS = new Symbol[] {
        new Symbol("&otimes;", Color.RED).setOutside(Color.RED, Color.BUILDING_FLOOR),
        new Symbol("&oplus;", Color.BLUE).setOutside(Color.BLUE, Color.BUILDING_FLOOR),
        new Symbol("&otimes;", Color.RED).setOutside(Color.RED, Color.BUILDING_FLOOR),
        new Symbol("&oplus;", Color.BLUE).setOutside(Color.BLUE, Color.BUILDING_FLOOR)
    };
    
    private final String boardID;
    private final int x;
    private final int y;
    private final State state;
    
    /**
     * Constructor.
     * @param boardID
     * @param x
     * @param y
     * @param state
     */
    private EuclideanTransporter(String boardID, int x, int y, State state) {
        super("Euclidean Transporter", SYMBOLS[0]);
        this.boardID = boardID;
        this.x = x;
        this.y = y;
        this.state = state;
    }
    public boolean canEnter(Agent agent, Cell from, Cell to, Direction direction) {
        // Agents won't enter transporter.
        return false;
    }
    public boolean canExit(Agent agent, Cell from, Cell to, Direction direction) {
        // Agents won't exit transporter.
        return false;
    }
    @Override
    public void onEnter(Event event, Agent agent, Cell from, Cell to, Direction dir) {
        if (state.isOn()) {
            if (agent == event.getPlayer()) {
                from.removeAgent(event.getPlayer());
                final Fade fade = new Fade(event, new Command() {
                    public void execute() {
                        Game.get().teleport(boardID, x, y);
                    }
                });
                to.getEffects().add(fade);
            }
        } else {
            Events.get().fireMessage(to, "You're standing on a complex device");
        }
    }

    public void onTick(Context ctx, Cell cell, int tick) {
        if (state.isOn() && tick%3==0) {
            Events.get().fireRerender(cell, this, SYMBOLS[tick%4]);
        }
    }
    
    /** Type serializer. */
    public static final Serializer SERIALIZER = new Serializer<EuclideanTransporter>() {
        public EuclideanTransporter create(String[] args) {
            return new EuclideanTransporter(args[1], Integer.parseInt(args[2]), Integer.parseInt(args[3]), State.byName(args[4]));
        }
        public EuclideanTransporter example() {
            return new EuclideanTransporter("", 0, 0, State.OFF);
        }
        public String store(EuclideanTransporter et) {
            return Util.format("EuclideanTransporter|{0}|{1}|{2}|{3}",
                et.boardID, Integer.toString(et.x), Integer.toString(et.y), et.state.getName());
        }
        public String template(String type) {
            return "EuclideanTransporter|{boardID}|{x}|{y}|{state}";
        }
        public String getTag() {
            return "Puzzle Terrain";
        }
};
}
