package oas.dreyka.oascore.client.boot.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import oas.dreyka.oascore.client.boot.InstallProblemGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(Minecraft.class)
abstract class MinecraftSetScreenMixin {
    @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true)
    private Screen oascore$holdOnInstallProblems(Screen requested) {
        return InstallProblemGate.screenFor(requested);
    }
}
