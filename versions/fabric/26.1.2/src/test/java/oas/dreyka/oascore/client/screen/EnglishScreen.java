package oas.dreyka.oascore.client.screen;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarrationThunk;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.FormattedCharSequence;

public final class EnglishScreen {
    private static final List<String> FILES = List.of("/assets/minecraft/lang/en_us.json", "/assets/oascore/lang/en_us.json");

    private EnglishScreen() {
    }

    public static void load() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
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
        StringBuilder title = new StringBuilder();
        widget.updateNarration(new NarrationElementOutput() {
            @Override
            public void add(NarratedElementType type, NarrationThunk<?> thunk) {
                if (type == NarratedElementType.TITLE) {
                    thunk.getText(title::append);
                }
            }

            @Override
            public NarrationElementOutput nest() {
                return this;
            }
        });
        return title.toString();
    }
}
