package oas.dreyka.oascore.client.screen.widget.popup.grid;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class GridCatalogTest {
    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void theChosenOnesComeFirstAndOnlyOnce() {
        assertEquals(List.of("minecraft:dirt", "minecraft:stone", "othermod:gear"), ids(catalog("minecraft:dirt"), ""));
    }

    @Test
    void aChosenNameTheGameDoesNotKnowIsStillShown() {
        GridCatalog catalog = catalog("gone:thing");
        assertEquals(List.of("gone:thing"), ids(catalog, "gone"));
        assertFalse(catalog.matching("gone").get(0).known());
    }

    @Test
    void aSearchReadsTheNameAndTheIdInAnyCase() {
        assertEquals(List.of("minecraft:stone"), ids(catalog(), " PIERRE "));
        assertEquals(List.of("othermod:gear"), ids(catalog(), "othermod roue"));
        assertEquals(List.of(), ids(catalog(), "diamond"));
    }

    private static List<String> ids(GridCatalog catalog, String typed) {
        return catalog.matching(typed).stream().map(GridEntry::id).toList();
    }

    private static GridCatalog catalog(String... chosen) {
        return GridCatalog.arranged(List.of(entry("minecraft:stone", "Pierre"), entry("minecraft:dirt", "Terre"),
            entry("othermod:gear", "Roue")), List.of(chosen));
    }

    private static GridEntry entry(String id, String name) {
        return GridEntry.of(id, Component.literal(name), ItemStack.EMPTY);
    }
}
