package us.asciiroth.client.items;

import us.asciiroth.client.board.Cell;
import us.asciiroth.client.core.Agent;
import us.asciiroth.client.core.Color;
import us.asciiroth.client.core.CombatStats;
import us.asciiroth.client.core.Event;
import us.asciiroth.client.core.Game;
import us.asciiroth.client.core.Serializer;
import us.asciiroth.client.core.Symbol;
import us.asciiroth.client.core.TypeOnlySerializer;

/**
 * A sword.
 *
 */
public class Sword extends AbstractItem implements MeleeWeapon {

    /** Constructor. */
    private Sword() {
        super("Sword", new Symbol("&dagger;", Color.WHITE).setOutside(Color.BLACK));
    }

    @Override
    public void onHit(Event event, Cell cell, Agent agent) {
        Game.get().damage(cell, agent, CombatStats.SWORD_DAMAGE);
    }
    /** Type serializer. */
    public static final Serializer SERIALIZER = new TypeOnlySerializer<Sword>() {
        public Sword create(String[] args) {
            return new Sword();
        }
        public String getTag() {
            return "Weapons";
        }
    };
}
