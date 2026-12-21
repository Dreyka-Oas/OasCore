package oas.dreyka.oascore.client.screen.widget.popup.grid.catalog;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * One thing of the grid.
 *
 * @param icon  empty when nothing in the game shows it, its first letters are drawn then
 * @param known false for a name of the list that this game does not have
 */
public record GridEntry(String id, Component name, ItemStack icon, boolean known, String searched) {
    static GridEntry of(String id, Component name, ItemStack icon) {
        return new GridEntry(id, name, icon, true, (name.getString() + " " + id).toLowerCase(Locale.ROOT));
    }

    static GridEntry unknown(String id) {
        return new GridEntry(id, Component.literal(id), ItemStack.EMPTY, false, id.toLowerCase(Locale.ROOT));
    }

    private static final int SHOWN_LETTERS = 2;

    public String letters() {
        String path = id.substring(id.indexOf(':') + 1);
        return known ? path.substring(0, Math.min(SHOWN_LETTERS, path.length())) : "?";
    }
}
