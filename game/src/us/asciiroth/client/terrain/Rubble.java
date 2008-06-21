package us.asciiroth.client.terrain;

import static us.asciiroth.client.core.Color.BARELY_BUILDING_WALL;
import static us.asciiroth.client.core.Color.BUILDING_FLOOR;
import static us.asciiroth.client.core.Color.NEARBLACK;
import static us.asciiroth.client.core.Flags.PENETRABLE;
import static us.asciiroth.client.core.Flags.TRAVERSABLE;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;

/**
 * Floor that has rubble on it. 
 */
public class Rubble extends AbstractTerrain {

    /** Constructor. */
    public Rubble() {
        super("Rubble-Strewn Floor", (TRAVERSABLE | PENETRABLE), 
            new Symbol("&there4;", NEARBLACK, null, BARELY_BUILDING_WALL, BUILDING_FLOOR));
    }
    /** Type serializer. */
    public static final Serializer<Rubble> SERIALIZER = new TypeOnlySerializer<Rubble>() {
        public Rubble create(String[] args) {
            return new Rubble();
        }
        public String getTag() {
            return "Room Features";
        }        
    };
}
