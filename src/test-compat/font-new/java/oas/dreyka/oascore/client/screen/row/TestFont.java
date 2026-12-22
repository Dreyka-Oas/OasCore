package oas.dreyka.oascore.client.screen.row;

import com.mojang.blaze3d.font.GlyphInfo;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GlyphSource;
import net.minecraft.client.gui.font.TextRenderable;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.font.glyphs.EffectGlyph;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.Style;
import net.minecraft.util.RandomSource;

/** A font for tests with no game window: every letter is six pixels wide. */
public final class TestFont {
    private static final BakedGlyph GLYPH = new BakedGlyph() {
        @Override
        public GlyphInfo info() {
            return GlyphInfo.simple(6);
        }

        @Override
        public TextRenderable.Styled createGlyph(float x, float y, int color, int shadowColor, Style style,
                                                 float boldOffset, float shadowOffset) {
            return null;
        }
    };
    private static final GlyphSource GLYPHS = new GlyphSource() {
        @Override
        public BakedGlyph getGlyph(int codepoint) {
            return GLYPH;
        }

        @Override
        public BakedGlyph getRandomGlyph(RandomSource random, int width) {
            return GLYPH;
        }
    };

    private TestFont() {
    }

    public static Font fixedWidth() {
        return new Font(new Font.Provider() {
            @Override
            public GlyphSource glyphs(FontDescription font) {
                return GLYPHS;
            }

            @Override
            public EffectGlyph effect() {
                return null;
            }
        });
    }
}
