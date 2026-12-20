package oas.dreyka.oascore.client.boot.mixin;

import net.minecraft.client.quickplay.QuickPlay;
import oas.dreyka.oascore.client.boot.InstallProblemGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The game started straight into a world would skip the screen that lists the install problems. */
@Mixin(QuickPlay.class)
abstract class QuickPlayConnectMixin {
    @Inject(method = "connect", at = @At("HEAD"), cancellable = true)
    private static void oascore$stayOnInstallProblems(CallbackInfo callback) {
        if (InstallProblemGate.holdsQuickPlay()) {
            callback.cancel();
        }
    }
}
