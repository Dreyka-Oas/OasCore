package oas.dreyka.oascore.client.screen.row;

import java.util.Locale;
import java.util.function.ToIntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.column.ModIcons;
import oas.dreyka.oascore.client.screen.widget.ShortText;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.ListFrame;

/** The title above the options of a mod or a category. */
public final class HeadingRow extends ListRow {
    private static final int TITLE_COLOR = 0xFFFFFFFF;
    private static final int SUBTITLE_COLOR = ScreenTexts.GREY;
    private static final int CATEGORY_HEIGHT = 44;
    private static final int MOD_HEIGHT = 52;
    private static final int ICON_GAP = 4;
    private static final int ICON_LIFT = 6;
    private static final int TITLE_LIFT = 8;
    private static final int LINE_GAP = 2;
    private static final int SEPARATOR_LIFT = 3;

    private final String modId;
    private final String category;
    private final Component title;
    private final Component subtitle;
    private final boolean modHeading;
    private final ToIntFunction<String> measure;
    private ShortText shownTitle;
    private ShortText shownSubtitle;

    private HeadingRow(Section section, Component title, Component subtitle, ToIntFunction<String> measure) {
        this.modId = section.modId();
        this.category = section.category();
        this.title = title;
        this.subtitle = subtitle;
        this.modHeading = category.isEmpty();
        this.measure = measure;
        fit();
    }

    public static HeadingRow mod(String modId, Component name, ToIntFunction<String> measure) {
        return new HeadingRow(new Section(modId, ""), name, Component.empty(), measure);
    }

    public static HeadingRow category(Section section, Component title, Side side, ToIntFunction<String> measure) {
        Component subtitle = Component.translatable("oascore.screen.side." + side.name().toLowerCase(Locale.ROOT));
        return new HeadingRow(section, title, subtitle, measure);
    }

    @Override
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
    protected void widthChanged() {
        fit();
    }

    private void fit() {
        int titleWidth = modHeading ? contentWidth() - ModIcons.SIZE - ICON_GAP : contentWidth();
        shownTitle = ShortText.of(measure, title.getString(), "", titleWidth);
        shownSubtitle = ShortText.of(measure, subtitle.getString(), "", contentWidth());
    }

    @Override
    public boolean isHeading(String modId, String category) {
        return this.modId.equals(modId) && this.category.equals(category);
    }

    @Override
    protected void draw(Canvas canvas, int mouseX, int mouseY, boolean hovered) {
        Font font = Minecraft.getInstance().font;
        int bottom = y() + height();
        if (modHeading) {
            int iconY = bottom - ModIcons.SIZE - ICON_LIFT;
            ModIcons.draw(canvas, modId, left(), iconY);
            canvas.text(font, shownTitle.shown(), left() + ModIcons.SIZE + ICON_GAP, iconY + ScreenTexts.TEXT_HALF_HEIGHT, TITLE_COLOR);
        } else {
            int titleY = bottom - 2 * font.lineHeight - TITLE_LIFT;
            canvas.text(font, shownTitle.shown(), left(), titleY, TITLE_COLOR);
            canvas.text(font, shownSubtitle.shown(), left(), titleY + font.lineHeight + LINE_GAP, SUBTITLE_COLOR);
            ListFrame.separator(canvas, left(), bottom - SEPARATOR_LIFT, contentWidth());
        }
        if (hovered) {
            shownTitle.tooltip(canvas, font, mouseX, mouseY);
        }
    }

    /** The mod and category a heading opens; a mod heading has an empty category. */
    public record Section(String modId, String category) {
    }
}
