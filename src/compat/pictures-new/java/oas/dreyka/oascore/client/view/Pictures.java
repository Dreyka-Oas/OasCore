package oas.dreyka.oascore.client.view;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import oas.dreyka.oascore.game.Names;

/** Gives the game a picture that is not in a resource pack. */
public final class Pictures {
    private Pictures() {
    }

    public static void register(String name, InputStream png) throws IOException {
        NativeImage image = NativeImage.read(png);
        Minecraft.getInstance().getTextureManager().register(Names.of(name), new DynamicTexture(() -> name, image));
    }
}
