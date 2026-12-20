package oas.dreyka.oascore.gametest.mixin;

import java.net.URI;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ConfirmLinkScreen.class)
public interface ConfirmLinkScreenAccessor {
    @Accessor("url")
    URI oascore$url();
}
