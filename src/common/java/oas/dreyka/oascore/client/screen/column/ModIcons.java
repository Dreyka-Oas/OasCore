package oas.dreyka.oascore.client.screen.column;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.Pictures;
import oas.dreyka.oascore.platform.Platform;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The icon each mod ships for the list of mods, read once. */
public final class ModIcons {
    public static final int SIZE = 16;
    static final String FALLBACK = "oascore:icon/unknown_mod";
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");
    private static final Map<String, Optional<String>> LOADED = new HashMap<>();

    private ModIcons() {
    }

    public static void draw(Canvas canvas, String modId, int x, int y) {
        LOADED.computeIfAbsent(modId, ModIcons::load).ifPresentOrElse(
            picture -> canvas.texture(picture, x, y, 0, 0, SIZE, SIZE, SIZE, SIZE),
            () -> canvas.sprite(FALLBACK, x, y, SIZE, SIZE));
    }

    private static Optional<String> load(String modId) {
        try {
            Optional<InputStream> icon = Platform.openIcon(modId);
            if (icon.isEmpty()) {
                return Optional.empty();
            }
            try (InputStream input = icon.get()) {
                String name = "oascore:mod_icon/" + modId;
                Pictures.register(name, input);
                return Optional.of(name);
            }
        } catch (IOException | UncheckedIOException e) {
            LOGGER.warn("OasCore cannot read the icon of {}", modId, e);
            return Optional.empty();
        }
    }
}
