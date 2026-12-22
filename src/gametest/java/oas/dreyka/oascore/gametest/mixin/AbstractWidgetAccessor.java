package oas.dreyka.oascore.gametest.mixin;

import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.WidgetTooltipHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Reads the tooltip of a widget. */
@Mixin(AbstractWidget.class)
public interface AbstractWidgetAccessor {
    @Accessor("tooltip")
    WidgetTooltipHolder oascore$tooltip();
}
