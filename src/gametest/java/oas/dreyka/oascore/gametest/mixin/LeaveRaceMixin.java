package oas.dreyka.oascore.gametest.mixin;

import net.minecraft.client.Minecraft;
import oas.dreyka.oascore.gametest.world.LeaveRace;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Holds the end of the server while a world is left, for the test that asks for it. */
@Mixin(Minecraft.class)
public abstract class LeaveRaceMixin {
    @Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;ZZ)V",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/client/server/IntegratedServer;halt(Z)V"))
    private void oascore$holdHalt(CallbackInfo ci) {
        LeaveRace.holdHalt();
    }
}
