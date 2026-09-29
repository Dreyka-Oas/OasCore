package oas.dreyka.oascore.client.screen.column;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

final class ModItem extends ColumnItem {
    private static final int NAME_COLOR = 0xFFFFFFFF;

    private final String modId;
    private final String label;
    private final Consumer<String> onMod;

    ModItem(String modId, String label, Consumer<String> onMod) {
        this.modId = modId;
        this.label = label;
        this.onMod = onMod;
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
    public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
        Font font = Minecraft.getInstance().font;
        ModIcons.draw(graphics, modId, getContentX(), getContentYMiddle() - ModIcons.SIZE / 2);
        int textX = getContentX() + ModIcons.SIZE + 4;
        String shown = font.plainSubstrByWidth(label, getContentRight() - textX);
        graphics.text(font, shown, textX, getContentYMiddle() - 4, NAME_COLOR);
    }

    @Override
    public Component getNarration() {
        return Component.literal(label);
    }
}
