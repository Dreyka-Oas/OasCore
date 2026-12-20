package oas.dreyka.oascore.game.mixin;

import net.minecraft.network.protocol.game.ServerboundClientInformationPacket;
import net.minecraft.server.level.ServerPlayer;
import oas.dreyka.oascore.game.PlayerLanguage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps the language of the client settings packet, see {@link PlayerLanguage}. */
@Mixin(ServerPlayer.class)
abstract class ServerPlayerLanguageMixin implements PlayerLanguage {
    @Unique
    private String oascore$language = "en_us";

    @Inject(method = "updateOptions", at = @At("HEAD"))
    private void oascore$keepLanguage(ServerboundClientInformationPacket packet, CallbackInfo callback) {
        oascore$language = packet.language();
    }

    @Override
    public String oascore$language() {
        return oascore$language;
    }
}
