package oas.dreyka.oascore.client.screen.row;

import java.util.List;
import net.minecraft.client.gui.components.ContainerObjectSelectionList;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;

public abstract class ListRow extends ContainerObjectSelectionList.Entry<ListRow> {
    public boolean isHeading(String modId, String category) {
        return false;
    }

    @Override
    public List<? extends GuiEventListener> children() {
        return List.of();
    }

    @Override
    public List<? extends NarratableEntry> narratables() {
        return List.of();
    }
}
