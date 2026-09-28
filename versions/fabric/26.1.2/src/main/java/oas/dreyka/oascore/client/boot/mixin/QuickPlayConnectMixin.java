package oas.dreyka.oascore.client.boot.mixin;

import com.mojang.realmsclient.client.RealmsClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.main.GameConfig;
import net.minecraft.client.quickplay.QuickPlay;
import oas.dreyka.oascore.client.boot.InstallProblemGate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(QuickPlay.class)
abstract class QuickPlayConnectMixin {
    @Inject(method = "connect", at = @At("HEAD"), cancellable = true)
    private static void oascore$stayOnInstallProblems(Minecraft minecraft, GameConfig.QuickPlayVariant variant,
            RealmsClient realmsClient, CallbackInfo callback) {
        if (InstallProblemGate.holdsQuickPlay(minecraft)) {
            callback.cancel();
        }
    }
}
