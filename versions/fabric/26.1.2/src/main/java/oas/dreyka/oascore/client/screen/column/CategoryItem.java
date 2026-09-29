package oas.dreyka.oascore.client.screen.column;

import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.widget.ShortText;

final class CategoryItem extends ColumnItem {
    private static final int CATEGORY_COLOR = 0xFFB8B8B8;
    private static final int INDENT = 10;

    private final String modId;
    private final String category;
    private final Component title;
    private final BiConsumer<String, String> onCategory;
    private ShortText label;

    CategoryItem(String modId, String category, Component title, BiConsumer<String, String> onCategory) {
        this.modId = modId;
        this.category = category;
        this.title = title;
        this.onCategory = onCategory;
        this.label = ShortText.whole(title.getString());
    }

    @Override
    protected void activate() {
        onCategory.accept(modId, category);
    }

    @Override
    public void setWidth(int width) {
        super.setWidth(width);
        label = ShortText.of(Minecraft.getInstance().font, title.getString(), getContentWidth() - INDENT);
    }

    @Override
    public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
        Font font = Minecraft.getInstance().font;
        graphics.text(font, label.shown(), getContentX() + INDENT, getContentYMiddle() - 4, CATEGORY_COLOR);
        if (hovered) {
            label.tooltip(graphics, font, mouseX, mouseY);
        }
    }

    @Override
    public Component getNarration() {
        return title;
    }
}
