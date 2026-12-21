package oas.dreyka.oascore.client.screen.column;

import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.ToIntFunction;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.widget.ShortText;
import oas.dreyka.oascore.client.view.Canvas;

final class CategoryItem extends ColumnItem {
    private static final int CATEGORY_COLOR = ScreenTexts.GREY;
    private static final int ACTIVE_COLOR = 0xFFFFFFFF;
    private static final int INDENT = 10;
    private static final int MARKER_WIDTH = 2;
    private static final int MARKER_LEFT = 2;

    private final String modId;
    private final String category;
    private final Component title;
    private final ToIntFunction<String> measure;
    private final BiConsumer<String, String> onCategory;
    private final BiPredicate<String, String> inView;
    private ShortText label;

    CategoryItem(String modId, String category, Component title, ToIntFunction<String> measure,
                 BiConsumer<String, String> onCategory, BiPredicate<String, String> inView) {
        this.inView = inView;
        this.modId = modId;
        this.category = category;
        this.title = title;
        this.measure = measure;
        this.onCategory = onCategory;
        this.label = fit();
    }

    ShortText label() {
        return label;
    }

    @Override
    protected void activate() {
        onCategory.accept(modId, category);
    }

    @Override
    protected void widthChanged() {
        label = fit();
    }

    private ShortText fit() {
        return ShortText.of(measure, title.getString(), "", contentWidth() - INDENT);
    }

    @Override
    protected void draw(Canvas canvas, int mouseX, int mouseY, boolean hovered) {
        Font font = Minecraft.getInstance().font;
        boolean shown = inView.test(modId, category);
        if (shown) {
            canvas.fill(left() + MARKER_LEFT, middle() - ScreenTexts.TEXT_HALF_HEIGHT, left() + MARKER_LEFT + MARKER_WIDTH,
                middle() + ScreenTexts.TEXT_HALF_HEIGHT, ACTIVE_COLOR);
        }
        int color = shown || hovered ? ACTIVE_COLOR : CATEGORY_COLOR;
        canvas.text(font, label.shown(), left() + INDENT, middle() - ScreenTexts.TEXT_HALF_HEIGHT, color);
        if (hovered) {
            label.tooltip(canvas, font, mouseX, mouseY);
        }
    }

    @Override
    protected Component narration() {
        return title;
    }
}
