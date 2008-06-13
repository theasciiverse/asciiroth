package us.asciiroth.client.terrain;

import static us.asciiroth.client.core.Color.BUILDING_FLOOR;
import static us.asciiroth.client.core.Color.BUILDING_WALL;
import static us.asciiroth.client.core.Color.NEARBLACK;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;

/**
 * Floor that has rubble on it. 
 */
public class Rubble extends FlatTerrain {

    /** Constructor. */
    public Rubble() {
        super("Rubble-Strewn Floor", 0L, 
            new Symbol("&there4;", NEARBLACK, null, BUILDING_WALL, BUILDING_FLOOR));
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
