package us.asciiroth.client.terrain.compound;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.Context;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.items.Bow;
import us.asciiroth.client.terrain.Decorator;
import us.asciiroth.client.terrain.Floor;
import us.asciiroth.client.util.Util;

/**
 * A utility terrain. When it receives a color event, it creates an item at 
 * the cell it decorates, regardless of whether there is an item of the 
 * same type there or not (if you wish to limit creation to only one item, 
 * trigger the color event using a "once" type trigger).
 *
 */
public class ItemCreator extends Decorator {

    private final Item item;
    
    /**
     * Constructor.
     * @param terrain
     * @param color
     * @param item
     */
    public ItemCreator(Terrain terrain, Color color, Item item) {
        super(terrain, 0L, color);
        this.item = item;
    }
    public Terrain proxy(Terrain terrain) {
        return new ItemCreator(terrain, color, item);
    }
    @Override
    public void onColorEventInternal(Context ctx, Cell cell) {
        cell.getBag().add(this.item);
    }
    /** Type serializer. */
    public static final Serializer<ItemCreator> SERIALIZER = new BaseSerializer<ItemCreator>() {
        public ItemCreator create(String[] args) {
            return new ItemCreator(unescTerrain(args[1]), Color.byName(args[2]), unescItem(args[3]));
        }
        public ItemCreator example() {
            return new ItemCreator(new Floor(), Color.STEELBLUE, new Bow());
        }
        public String store(ItemCreator ic) {
            return Util.format("ItemCreator|{0}|{1}|{2}", esc(ic.terrain), ic.color.getName(), esc(ic.item));
        }
        public String template(String type) {
            return "ItemCreator|{terrain}|{color}|{item}";
        }
        public String getTag() {
            return "Utility Terrain";
        }
    };
}
