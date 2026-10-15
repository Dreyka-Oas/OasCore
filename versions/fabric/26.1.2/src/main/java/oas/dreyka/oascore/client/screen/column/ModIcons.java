package oas.dreyka.oascore.client.screen.column;

import com.mojang.blaze3d.platform.NativeImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class ModIcons {
    public static final int SIZE = 16;
    static final Identifier FALLBACK = Identifier.fromNamespaceAndPath("oascore", "icon/unknown_mod");
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");
    private static final Map<String, Optional<Identifier>> LOADED = new HashMap<>();

    private ModIcons() {
    }

    public static void draw(GuiGraphicsExtractor graphics, String modId, int x, int y) {
        LOADED.computeIfAbsent(modId, ModIcons::load).ifPresentOrElse(
            texture -> graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, SIZE, SIZE, SIZE, SIZE),
            () -> graphics.blitSprite(RenderPipelines.GUI_TEXTURED, FALLBACK, x, y, SIZE, SIZE));
    }

    private static Optional<Identifier> load(String modId) {
        Optional<Path> icon = FabricLoader.getInstance().getModContainer(modId)
            .flatMap(mod -> mod.getMetadata().getIconPath(64).flatMap(mod::findPath));
        if (icon.isEmpty()) {
            return Optional.empty();
        }
        try (InputStream input = Files.newInputStream(icon.get())) {
            Identifier texture = Identifier.fromNamespaceAndPath("oascore", "mod_icon/" + modId);
            DynamicTexture image = new DynamicTexture(() -> "OasCore icon of " + modId, NativeImage.read(input));
            Minecraft.getInstance().getTextureManager().register(texture, image);
            return Optional.of(texture);
        } catch (IOException e) {
            LOGGER.warn("OasCore cannot read the icon of {}", modId, e);
            return Optional.empty();
        }
    }
}
