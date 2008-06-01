package us.asciiroth.client.terrain;

import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;

/**
 * Floor that has rubble on it. 
 */
public class Rubble extends FlatTerrain {

    /** Constructor. */
    public Rubble() {
        super("Rubble-Strewn Floor", new Symbol("&there4;", Color.LESSNEARBLACK)
            .setOutside(Color.BUILDING_WALL, Color.BUILDING_FLOOR));
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<Rubble>() {
        public Rubble create(String[] args) {
            return new Rubble();
        }
        public String getTag() {
            return "Room Features";
        }        
    };
}
