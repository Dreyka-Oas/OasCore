package oas.dreyka.oascore.client.screen.widget.popup.grid.catalog;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import oas.dreyka.oascore.api.option.list.IdKind;

/** Everything the grid offers, read from the game so that the content of the other mods is there too. */
public final class GridCatalog {
    private static final Set<String> NOT_OFFERED = Set.of("minecraft:air", "minecraft:player");

    private final List<GridEntry> entries;

    private GridCatalog(List<GridEntry> entries) {
        this.entries = entries;
    }

    public static GridCatalog of(IdKind kind, List<String> chosen) {
        return arranged(kind == IdKind.ENTITY ? entities() : items(), chosen);
    }

    /** The chosen ones come first, also those this game does not know, so that they can be taken off. */
    static GridCatalog arranged(List<GridEntry> offered, List<String> chosen) {
        Map<String, GridEntry> byId = new HashMap<>();
        offered.forEach(entry -> byId.put(entry.id(), entry));
        List<GridEntry> arranged = new ArrayList<>(offered.size());
        chosen.forEach(id -> arranged.add(byId.getOrDefault(id, GridEntry.unknown(id))));
        Set<String> first = new HashSet<>(chosen);
        offered.stream().filter(entry -> !first.contains(entry.id())).forEach(arranged::add);
        return new GridCatalog(List.copyOf(arranged));
    }

    public int size() {
        return entries.size();
    }

    /** Every word typed has to be in the name or in the id. */
    public List<GridEntry> matching(String typed) {
        String wanted = typed.strip().toLowerCase(Locale.ROOT);
        if (wanted.isEmpty()) {
            return entries;
        }
        List<String> words = List.of(wanted.split("\\s+"));
        return entries.stream().filter(entry -> words.stream().allMatch(entry.searched()::contains)).toList();
    }

    private static List<GridEntry> items() {
        List<GridEntry> found = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            String id = BuiltInRegistries.ITEM.getKey(item).toString();
            if (!NOT_OFFERED.contains(id)) {
                ItemStack icon = icon(item);
                found.add(GridEntry.of(id, icon.isEmpty() ? Component.literal(id) : icon.getHoverName(), icon));
            }
        }
        return found;
    }

    private static List<GridEntry> entities() {
        Map<String, Item> items = new HashMap<>();
        for (Item item : BuiltInRegistries.ITEM) {
            items.put(BuiltInRegistries.ITEM.getKey(item).toString(), item);
        }
        List<GridEntry> found = new ArrayList<>();
        for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
            String id = BuiltInRegistries.ENTITY_TYPE.getKey(type).toString();
            if (!NOT_OFFERED.contains(id)) {
                // A boat or an arrow has no egg but an item of its own name.
                Item shown = items.getOrDefault(id + "_spawn_egg", items.get(id));
                found.add(GridEntry.of(id, type.getDescription(), shown == null ? ItemStack.EMPTY : icon(shown)));
            }
        }
        return found;
    }

    /** The newest versions give items their content when a world opens: before that, a stack cannot be made. */
    private static ItemStack icon(Item item) {
        return Minecraft.getInstance().level == null ? ItemStack.EMPTY : new ItemStack(item);
    }
}
