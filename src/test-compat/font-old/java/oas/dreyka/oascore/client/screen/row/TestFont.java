package oas.dreyka.oascore.client.screen.row;

import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.font.SheetGlyphInfo;
import java.util.function.Function;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;

/** A font for tests with no game window: every letter is six pixels wide. */
public final class TestFont {
    private static final GlyphInfo GLYPH = new GlyphInfo() {
        @Override
        public float getAdvance() {
            return 6;
        }

        @Override
        public BakedGlyph bake(Function<SheetGlyphInfo, BakedGlyph> baker) {
            return null;
        }
    };

    private TestFont() {
    }

    public static Font fixedWidth() {
        FontSet letters = new FontSet(null, null) {
            @Override
            public GlyphInfo getGlyphInfo(int codepoint, boolean filtered) {
                return GLYPH;
            }
        };
        return new Font(font -> letters, false);
    }
}
