package us.asciiroth.client.items;

import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;

import com.google.gwt.user.client.Random;

/**
 * A good old exploding fireball that does massive amounts of damage.
 * This is a grenade that implements ammunition (and thus is transient),
 * as well as some further animation.
 * 
 * TODO: Need to verify that this can be saved.
 */
public class Fireball extends Grenade implements Ammunition {

    private static final Symbol[] SYMBOLS = new Symbol[] {
        new Symbol("*", Color.RED),
        new Symbol("*", Color.ORANGE),
        new Symbol("*", Color.RED),
        new Symbol("*", Color.YELLOW)
    };
    
    /** Constructor. */
    private Fireball() {
        super("Fireball", SYMBOLS[0]);
    }
    public int getFlightDistance() {
        return 14;
    }
    @Override
    public Symbol getSymbol() {
        return SYMBOLS[Random.nextInt(4)];
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<Fireball>() {
        public Fireball create(String[] args) {
            return new Fireball();
        }
        public String getTag() {
            return "Weapon";
        }
    };
}
