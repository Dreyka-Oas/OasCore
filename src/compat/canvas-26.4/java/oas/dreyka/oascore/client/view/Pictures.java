package oas.dreyka.oascore.client.view;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureResources;
import oas.dreyka.oascore.game.Names;

/** Gives the game a picture that is not in a resource pack. */
public final class Pictures {
    private Pictures() {
    }

    public static void register(String name, InputStream png) throws IOException {
        try (NativeImage image = NativeImage.read(png)) {
            Minecraft.getInstance().getTextureManager().registerProvider(Names.of(name),
                new ExternalTextureProvider(TextureResources.from2dImage(() -> name, image)));
        }
    }
}
