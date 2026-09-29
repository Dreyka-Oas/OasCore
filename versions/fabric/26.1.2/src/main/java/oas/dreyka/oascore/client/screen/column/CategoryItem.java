package oas.dreyka.oascore.client.screen.column;

import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

final class CategoryItem extends ColumnItem {
    private static final int CATEGORY_COLOR = 0xFFB8B8B8;

    private final String modId;
    private final String category;
    private final Component title;
    private final BiConsumer<String, String> onCategory;

    CategoryItem(String modId, String category, Component title, BiConsumer<String, String> onCategory) {
        this.modId = modId;
        this.category = category;
        this.title = title;
        this.onCategory = onCategory;
    }

    @Override
    protected void activate() {
        onCategory.accept(modId, category);
    }

    @Override
    public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
        graphics.text(Minecraft.getInstance().font, title, getContentX() + 10, getContentYMiddle() - 4, CATEGORY_COLOR);
    }

    @Override
    public Component getNarration() {
        return title;
    }
}
