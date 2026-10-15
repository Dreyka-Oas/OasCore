package oas.dreyka.oascore.client.screen.row;

import java.util.Locale;
import java.util.function.ToIntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.column.ModIcons;
import oas.dreyka.oascore.client.screen.widget.ShortText;

public final class HeadingRow extends ListRow {
    private static final int TITLE_COLOR = 0xFFFFFFFF;
    private static final int SUBTITLE_COLOR = ScreenTexts.GREY;
    private static final int CATEGORY_HEIGHT = 44;
    private static final int MOD_HEIGHT = 52;
    private static final int ICON_GAP = 4;

    private final String modId;
    private final String category;
    private final Component title;
    private final Component subtitle;
    private final boolean modHeading;
    private final ToIntFunction<String> measure;
    private ShortText shownTitle;
    private ShortText shownSubtitle;

    private HeadingRow(String modId, String category, Component title, Component subtitle, boolean modHeading,
                       ToIntFunction<String> measure) {
        this.modId = modId;
        this.category = category;
        this.title = title;
        this.subtitle = subtitle;
        this.modHeading = modHeading;
        this.measure = measure;
        fit();
    }

    public static HeadingRow mod(String modId, Component name, ToIntFunction<String> measure) {
        return new HeadingRow(modId, "", name, Component.empty(), true, measure);
    }

    public static HeadingRow category(String modId, String category, Component title, Side side,
                                      ToIntFunction<String> measure) {
        Component subtitle = Component.translatable("oascore.screen.side." + side.name().toLowerCase(Locale.ROOT));
        return new HeadingRow(modId, category, title, subtitle, false, measure);
    }

    public int height() {
        return modHeading ? MOD_HEIGHT : CATEGORY_HEIGHT;
    }

    public String modId() {
        return modId;
    }

    public String category() {
        return category;
    }

    ShortText title() {
        return shownTitle;
    }

    ShortText subtitle() {
        return shownSubtitle;
    }

    @Override
    public void setWidth(int width) {
        super.setWidth(width);
        fit();
    }

    private void fit() {
        int titleWidth = modHeading ? getContentWidth() - ModIcons.SIZE - ICON_GAP : getContentWidth();
        shownTitle = ShortText.of(measure, title.getString(), "", titleWidth);
        shownSubtitle = ShortText.of(measure, subtitle.getString(), "", getContentWidth());
    }

    @Override
    public boolean isHeading(String modId, String category) {
        return this.modId.equals(modId) && this.category.equals(category);
    }

    @Override
    public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
        Font font = Minecraft.getInstance().font;
        int bottom = getY() + getHeight();
        if (modHeading) {
            int iconY = bottom - ModIcons.SIZE - 6;
            ModIcons.draw(graphics, modId, getContentX(), iconY);
            graphics.text(font, shownTitle.shown(), getContentX() + ModIcons.SIZE + ICON_GAP, iconY + 4, TITLE_COLOR);
        } else {
            int titleY = bottom - 2 * font.lineHeight - 8;
            graphics.text(font, shownTitle.shown(), getContentX(), titleY, TITLE_COLOR);
            graphics.text(font, shownSubtitle.shown(), getContentX(), titleY + font.lineHeight + 2, SUBTITLE_COLOR);
            graphics.blit(RenderPipelines.GUI_TEXTURED, separator(), getContentX(), bottom - 3, 0, 0,
                getContentWidth(), 2, 32, 2);
        }
        if (hovered) {
            shownTitle.tooltip(graphics, font, mouseX, mouseY);
        }
    }

    private static Identifier separator() {
        return Minecraft.getInstance().level == null ? Screen.HEADER_SEPARATOR : Screen.INWORLD_HEADER_SEPARATOR;
    }
}
