package oas.dreyka.oascore.client.screen;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.FormattedCharSequence;
import oas.dreyka.oascore.config.fixture.GameBoot;

/** Loads the English texts of the screen for tests with no game window. */
public final class EnglishScreen {
    private static final List<String> FILES = List.of("/assets/minecraft/lang/en_us.json", "/assets/oascore/lang/en_us.json");

    private EnglishScreen() {
    }

    public static void load() {
        GameBoot.start();
        Map<String, String> texts = new HashMap<>();
        for (String file : FILES) {
            try (InputStream input = EnglishScreen.class.getResourceAsStream(file)) {
                Language.loadFromJson(input, texts::put);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        }
        Language.inject(new Language() {
            @Override
            public String getOrDefault(String key, String fallback) {
                return texts.getOrDefault(key, fallback);
            }

            @Override
            public boolean has(String key) {
                return texts.containsKey(key);
            }

            @Override
            public boolean isDefaultRightToLeft() {
                return false;
            }

            @Override
            public FormattedCharSequence getVisualOrder(FormattedText text) {
                return FormattedCharSequence.EMPTY;
            }
        });
    }

    public static String title(AbstractWidget widget) {
        return Narrated.text(widget, NarratedElementType.TITLE);
    }

    public static String hint(AbstractWidget widget) {
        return Narrated.text(widget, NarratedElementType.HINT);
    }
}
