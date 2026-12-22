package oas.dreyka.oascore.gametest.mixin;

import java.time.Duration;
import net.minecraft.client.gui.components.WidgetTooltipHolder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Reads when a tooltip is due. */
@Mixin(WidgetTooltipHolder.class)
public interface WidgetTooltipHolderAccessor {
    @Accessor("delay")
    Duration oascore$delay();

    @Accessor("displayStartTime")
    long oascore$displayStartTime();

    @Accessor("wasDisplayed")
    boolean oascore$wasDisplayed();
}
