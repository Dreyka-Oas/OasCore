package oas.dreyka.oascore.client.screen.column;

import java.util.function.Consumer;
import java.util.function.ToIntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.widget.ShortText;

final class ModItem extends ColumnItem {
    private static final int NAME_COLOR = 0xFFFFFFFF;
    private static final int LEAST_TEXT_WIDTH = 24;

    private final String modId;
    private final String name;
    private final String count;
    private final ToIntFunction<String> measure;
    private final Consumer<String> onMod;
    private ShortText label;

    ModItem(String modId, String name, String count, ToIntFunction<String> measure, Consumer<String> onMod) {
        this.modId = modId;
        this.name = name;
        this.count = count;
        this.measure = measure;
        this.onMod = onMod;
        this.label = fit();
    }

    ShortText label() {
        return label;
    }

    @Override
    protected void activate() {
        onMod.accept(modId);
    }

    @Override
    protected boolean isMod(String candidate) {
        return modId.equals(candidate);
    }

    @Override
    public void setWidth(int width) {
        super.setWidth(width);
        label = fit();
    }

    private ShortText fit() {
        int textWidth = getContentWidth() - ModIcons.SIZE - 4;
        return textWidth < LEAST_TEXT_WIDTH
            ? ShortText.hidden(name + count)
            : ShortText.of(measure, name, count, textWidth);
    }

    @Override
    public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
        Font font = Minecraft.getInstance().font;
        ModIcons.draw(graphics, modId, getContentX(), getContentYMiddle() - ModIcons.SIZE / 2);
        graphics.text(font, label.shown(), getContentX() + ModIcons.SIZE + 4, getContentYMiddle() - 4, NAME_COLOR);
        if (hovered) {
            label.tooltip(graphics, font, mouseX, mouseY);
        }
    }

    @Override
    public Component getNarration() {
        return Component.literal(name + count);
    }
}
