package oas.dreyka.oascore.client.screen.column;

import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.input.MouseButtonEvent;

public abstract class ColumnItem extends ObjectSelectionList.Entry<ColumnItem> {
    protected abstract void activate();

    protected boolean isMod(String modId) {
        return false;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        activate();
        return false;
    }
}
