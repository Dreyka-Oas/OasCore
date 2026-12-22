package oas.dreyka.oascore.client.screen.column;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.KeyPress;
import oas.dreyka.oascore.client.view.scroll.ScrollList;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;

/** The left column, with the mods and their categories. */
public final class ModColumn extends ScrollList<ColumnItem> {
    public static final int WIDTH = 130;
    public static final int COMPACT_WIDTH = 36;
    private static final int ROW_SIDES = 12;
    private static final int SELECTED_FILL = ScreenTexts.HIGHLIGHT_FILL;
    private static final int OUTLINE = 0xFFFFFFFF;
    private static final int OUTLINED = 0xFF000000;

    private final int wide;
    private final ColumnHooks hooks;
    private ColumnItem selected;

    public ModColumn(int width, ColumnHooks hooks) {
        super(true, ColumnItem.HEIGHT);
        this.wide = width;
        this.hooks = hooks;
    }

    @Override
    protected void drawUnder(Canvas canvas, ColumnItem item) {
        if (item != selected) {
            return;
        }
        int right = item.x() + item.width();
        int bottom = item.y() + item.height();
        if (isFocused() && Minecraft.getInstance().getLastInputType().isKeyboard()) {
            canvas.fill(item.x(), item.y(), right, bottom, OUTLINE);
            canvas.fill(item.x() + 1, item.y() + 1, right - 1, bottom - 1, OUTLINED);
        } else {
            canvas.fill(item.x(), item.y(), right, bottom, SELECTED_FILL);
        }
    }

    @Override
    protected int rowWidth() {
        return getWidth() - ROW_SIDES;
    }

    public void showMods(ScreenModel model, String selectedMod) {
        List<ColumnItem> items = new ArrayList<>();
        for (String modId : model.modIds()) {
            items.add(new ModItem(modId, model.modName(modId), "", hooks));
            if (modId.equals(selectedMod) && wide >= WIDTH) {
                categories(model, modId).forEach((category, title) ->
                    items.add(new CategoryItem(modId, category, title, hooks)));
            }
        }
        show(items);
        selected = items.stream().filter(item -> item.isMod(selectedMod)).findFirst().orElse(null);
    }

    public void showMatches(ScreenModel model, Map<String, List<OptionSchema>> found) {
        selected = null;
        show(found.entrySet().stream()
            .<ColumnItem>map(entry -> new ModItem(entry.getKey(), model.modName(entry.getKey()),
                " (" + entry.getValue().size() + ")", hooks))
            .toList());
    }

    @Override
    protected boolean clickRow(ColumnItem item) {
        selected = item;
        item.activate();
        return true;
    }

    @Override
    protected boolean takesKey(KeyPress key) {
        if (key.isSelection() && selected != null) {
            selected.activate();
            return true;
        }
        if (key.isUp() || key.isDown()) {
            neighbour(key.isUp() ? -1 : 1).ifPresent(next -> {
                clickRow(next);
                Optional.ofNullable(selected).ifPresent(this::reveal);
            });
            return true;
        }
        return false;
    }

    private Optional<ColumnItem> neighbour(int step) {
        int index = selected == null && step < 0 ? rows().size() - 1 : rows().indexOf(selected) + step;
        return index >= 0 && index < rows().size() ? Optional.of(rows().get(index)) : Optional.empty();
    }

    @Override
    protected Component narration() {
        return selected == null ? CommonComponents.EMPTY : selected.narration();
    }

    private static Map<String, Component> categories(ScreenModel model, String modId) {
        Map<String, Component> categories = new LinkedHashMap<>();
        model.options(modId).forEach(option ->
            categories.putIfAbsent(option.category(), ScreenTexts.categoryTitle(modId, option)));
        return categories;
    }
}
