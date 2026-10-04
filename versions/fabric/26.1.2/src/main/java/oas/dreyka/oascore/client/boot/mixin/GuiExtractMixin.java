package oas.dreyka.oascore.client.boot.mixin;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
abstract class GuiExtractMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void oascore$hideUnderSettings(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo info) {
        if (Minecraft.getInstance().screen instanceof ConfigScreen) {
            info.cancel();
        }
    }
}
