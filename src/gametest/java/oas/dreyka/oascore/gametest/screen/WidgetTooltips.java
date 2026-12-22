package oas.dreyka.oascore.gametest.screen;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.util.Util;
import oas.dreyka.oascore.gametest.mixin.AbstractWidgetAccessor;
import oas.dreyka.oascore.gametest.mixin.WidgetTooltipHolderAccessor;

/** Tells when a tooltip is about to show. */
public final class WidgetTooltips {
    private WidgetTooltips() {
    }

    public static boolean dueOnNextFrame(AbstractWidget widget) {
        WidgetTooltipHolderAccessor holder = (WidgetTooltipHolderAccessor) ((AbstractWidgetAccessor) widget).oascore$tooltip();
        return holder.oascore$wasDisplayed()
            && Util.getMillis() - holder.oascore$displayStartTime() > holder.oascore$delay().toMillis();
    }
}
