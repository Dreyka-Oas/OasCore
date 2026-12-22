package oas.dreyka.oascore.client.screen.column;

import java.util.function.Consumer;
import java.util.function.ToIntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.widget.ShortText;
import oas.dreyka.oascore.client.view.Canvas;

/** A mod in the left column, with its icon and its name. */
final class ModItem extends ColumnItem {
    private static final int NAME_COLOR = 0xFFFFFFFF;
    private static final int LEAST_TEXT_WIDTH = 24;
    private static final int ICON_GAP = 4;

    private final String modId;
    private final String name;
    private final String count;
    private final ToIntFunction<String> measure;
    private final Consumer<String> onMod;
    private ShortText label;

    ModItem(String modId, String name, String count, ColumnHooks hooks) {
        this.modId = modId;
        this.name = name;
        this.count = count;
        this.measure = hooks.measure();
        this.onMod = hooks.onMod();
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
    protected void widthChanged() {
        label = fit();
    }

    private ShortText fit() {
        int textWidth = contentWidth() - ModIcons.SIZE - ICON_GAP;
        return textWidth < LEAST_TEXT_WIDTH
            ? ShortText.hidden(name + count)
            : ShortText.of(measure, name, count, textWidth);
    }

    @Override
    protected void draw(Canvas canvas, int mouseX, int mouseY, boolean hovered) {
        Font font = Minecraft.getInstance().font;
        ModIcons.draw(canvas, modId, left(), middle() - ModIcons.SIZE / 2);
        canvas.text(font, label.shown(), left() + ModIcons.SIZE + ICON_GAP, middle() - ScreenTexts.TEXT_HALF_HEIGHT, NAME_COLOR);
        if (hovered) {
            label.tooltip(canvas, font, mouseX, mouseY);
        }
    }

    @Override
    protected Component narration() {
        return Component.literal(name + count);
    }
}
