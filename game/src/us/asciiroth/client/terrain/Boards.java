package us.asciiroth.client.terrain;

import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;

/**
 * Floor that has crate boards on it. 
 */
public class Boards extends FlatTerrain {

    /** Constructor. */
    public Boards() {
        super("Board-Strewn Floor", new Symbol("&ne;", Color.LESSNEARBLACK)
            .setOutside(Color.BUILDING_WALL, Color.BUILDING_FLOOR));
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<Boards>() {
        public Boards create(String[] args) {
            return new Boards();
        }
        public String getTag() {
            return "Room Features";
        }        
    };
}
