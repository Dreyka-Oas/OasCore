package oas.dreyka.oascore.client.screen.row;

import java.util.function.ToIntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.widget.ShortText;

public final class HeadingRow extends ListRow {
    private static final int MOD_COLOR = 0xFFFFFFFF;
    private static final int CATEGORY_COLOR = 0xFFFFD36B;
    private static final int LINE_COLOR = 0x40FFFFFF;

    private final String modId;
    private final String category;
    private final Component title;
    private final int color;
    private final ToIntFunction<String> measure;
    private ShortText shown = ShortText.whole("");

    private HeadingRow(String modId, String category, Component title, int color, ToIntFunction<String> measure) {
        this.modId = modId;
        this.category = category;
        this.title = title;
        this.color = color;
        this.measure = measure;
    }

    public static HeadingRow mod(String modId, Component name, ToIntFunction<String> measure) {
        return new HeadingRow(modId, "", name, MOD_COLOR, measure);
    }

    public static HeadingRow category(String modId, String category, Component title, ToIntFunction<String> measure) {
        return new HeadingRow(modId, category, title, CATEGORY_COLOR, measure);
    }

    ShortText title() {
        return shown;
    }

    @Override
    public void setWidth(int width) {
        super.setWidth(width);
        shown = ShortText.of(measure, title.getString(), "", getContentWidth());
    }

    @Override
    public boolean isHeading(String modId, String category) {
        return this.modId.equals(modId) && this.category.equals(category);
    }

    @Override
    public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
        Font font = Minecraft.getInstance().font;
        graphics.text(font, shown.shown(), getContentX(), getContentBottom() - font.lineHeight - 2, color);
        graphics.horizontalLine(getContentX(), getContentRight(), getContentBottom() - 1, LINE_COLOR);
        if (hovered) {
            shown.tooltip(graphics, font, mouseX, mouseY);
        }
    }
}
