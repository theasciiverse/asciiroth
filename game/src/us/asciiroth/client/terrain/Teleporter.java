package us.asciiroth.client.terrain;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Animated;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Direction;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Player;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.effects.Fade;
import us.asciiroth.client.event.Events;
import us.asciiroth.client.util.Util;

import com.google.gwt.user.client.Command;

/**
 * When the player enters this terrain, he or she is teleported to the indicated 
 * map and position. Be careful because this class does no error checking and the 
 * game will fail if the map is not valid. 
 *
 */
public class Teleporter extends LowImpassableTerrain implements Animated {

    private final String boardID;
    private final int x;
    private final int y;
    
    private static Symbol[] SYMBOLS = new Symbol[] {
        new Symbol("&#8734;", Color.RED).setOutside(Color.RED, Color.BUILDING_FLOOR),
        new Symbol("&#8734;", Color.SALMON).setOutside(Color.SALMON, Color.BUILDING_FLOOR),
        new Symbol("&#8734;", Color.ORANGE).setOutside(Color.ORANGE, Color.BUILDING_FLOOR),
        new Symbol("&#8734;", Color.WHITE).setOutside(Color.WHITE, Color.BUILDING_FLOOR)
    };
    
    /**
     * Constructor.
     * @param boardID
     * @param x
     * @param y
     */
    private Teleporter(String boardID, int x, int y) {
        super("Teleporter", SYMBOLS[3]);
        this.boardID = boardID;
        this.x = x;
        this.y = y;
    }
    @Override
    public void onEnter(final Event event, Agent agent, final Cell from, final Cell to, Direction dir) {
        // TODO: Duplicated in cave entrance...
        event.cancel();
        Player player = event.getPlayer();
        if (from.containsPlayer()) {
            from.removeAgent(player);
            final Fade fade = new Fade(player.getSymbol(), new Command() {
                public void execute() {
                    Game.get().teleport(boardID, x, y);
                }
            });
            to.getEffects().add(fade);
        }
    }
    public void onTick(Context ctx, Cell cell, int tick) {
        Events.get().fireRerender(cell, this, SYMBOLS[(int)tick % 4]);
    }
    
    /** Type serializer. */
    public static final Serializer SERIALIZER = new Serializer<Teleporter>() {
        public Teleporter create(String[] args) {
            return new Teleporter(args[1], Integer.parseInt(args[2]), Integer.parseInt(args[3]));
        }
        public Teleporter example() {
            return new Teleporter("", 0, 0);
        }
        public String store(Teleporter t) {
            return Util.format("Teleporter|{0}|{1}|{2}",
                t.boardID, Integer.toString(t.x), Integer.toString(t.y));
        }
        public String template(String type) {
            return "Teleporter|{boardID}|{x}|{y}";
        }
        public String getTag() {
            return "Room Features";
        }
    };
}
