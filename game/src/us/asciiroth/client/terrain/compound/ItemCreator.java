package us.asciiroth.client.terrain.compound;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.BaseSerializer;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.HasColor;
import us.asciiroth.client.core.Item;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Terrain;
import us.asciiroth.client.items.Bow;
import us.asciiroth.client.terrain.Decorator;
import us.asciiroth.client.terrain.Floor;
import us.asciiroth.client.util.Util;

/**
 * When this decorator receives a color event, it creates an 
 * item at the indicated cell, regardless of whether there is an item of
 * the same type there or not (if you wish to control this, trigger
 * the event using a "once" type trigger). 
 *
 */
public class ItemCreator extends Decorator implements HasColor {

    private final Color color;
    private final Item item;
    
    /**
     * Constructor.
     * @param terrain
     * @param color
     * @param item
     */
    public ItemCreator(Terrain terrain, Color color, Item item) {
        super(terrain);
        this.color = color;
        this.item = item;
    }
    public Color getColor() {
        return color;
    }
    @Override
    public void onTriggerInternal(Cell cell) {
        cell.getBag().add(this.item);
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new BaseSerializer<ItemCreator>() {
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
    };
}
