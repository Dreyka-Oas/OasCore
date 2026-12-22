package oas.dreyka.oascore.gametest.mixin;

import java.net.URI;
import net.minecraft.client.gui.screens.ConfirmLinkScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Reads the link of the confirmation screen, on the game versions that keep it as a URI. */
@Mixin(ConfirmLinkScreen.class)
public interface ConfirmLinkScreenAccessor {
    @Accessor("url")
    URI oascore$url();
}
