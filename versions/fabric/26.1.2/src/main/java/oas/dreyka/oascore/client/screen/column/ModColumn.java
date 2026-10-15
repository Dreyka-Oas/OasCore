package oas.dreyka.oascore.client.screen.column;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.navigation.ScreenDirection;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

public final class ModColumn extends ObjectSelectionList<ColumnItem> {
    public static final int WIDTH = 130;
    public static final int COMPACT_WIDTH = 36;
    private static final int ITEM_HEIGHT = 20;

    private final Consumer<String> onMod;
    private static final int SELECTED_FILL = ScreenTexts.HIGHLIGHT_FILL;

    private final BiConsumer<String, String> onCategory;
    private final BiPredicate<String, String> inView;

    public ModColumn(Minecraft minecraft, int width, Consumer<String> onMod, BiConsumer<String, String> onCategory,
                     BiPredicate<String, String> inView) {
        super(minecraft, width, 0, 0, ITEM_HEIGHT);
        this.onMod = onMod;
        this.onCategory = onCategory;
        this.inView = inView;
    }

    @Override
    protected void extractSelection(GuiGraphicsExtractor graphics, ColumnItem item, int outlineColor) {
        if (isFocused() && minecraft.getLastInputType().isKeyboard()) {
            super.extractSelection(graphics, item, outlineColor);
            return;
        }
        graphics.fill(item.getX(), item.getY(), item.getX() + item.getWidth(), item.getY() + item.getHeight(), SELECTED_FILL);
    }

    @Override
    public int getRowWidth() {
        return width - 12;
    }

    public void showMods(ScreenModel model, String selectedMod) {
        List<ColumnItem> items = new ArrayList<>();
        for (String modId : model.modIds()) {
            items.add(new ModItem(modId, model.modName(modId), "", minecraft.font::width, onMod));
            if (modId.equals(selectedMod) && width >= WIDTH) {
                categories(model, modId).forEach((category, title) ->
                    items.add(new CategoryItem(modId, category, title, minecraft.font::width, onCategory, inView)));
            }
        }
        replaceEntries(items);
        items.stream().filter(item -> item.isMod(selectedMod)).findFirst().ifPresent(this::setSelected);
    }

    public void showMatches(ScreenModel model, Map<String, List<OptionSchema>> found) {
        replaceEntries(found.entrySet().stream()
            .<ColumnItem>map(entry -> new ModItem(entry.getKey(), model.modName(entry.getKey()),
                " (" + entry.getValue().size() + ")", minecraft.font::width, onMod))
            .toList());
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        ColumnItem selected = getSelected();
        if (event.isSelection() && selected != null) {
            selected.activate();
            return true;
        }
        if (event.isUp() || event.isDown()) {
            ColumnItem next = nextEntry(event.isUp() ? ScreenDirection.UP : ScreenDirection.DOWN);
            if (next != null) {
                setFocused(next);
                next.activate();
                Optional.ofNullable(getSelected()).ifPresent(this::setFocused);
            }
            return true;
        }
        return super.keyPressed(event);
    }

    private static Map<String, Component> categories(ScreenModel model, String modId) {
        Map<String, Component> categories = new LinkedHashMap<>();
        model.options(modId).forEach(option ->
            categories.putIfAbsent(option.category(), ScreenTexts.categoryTitle(modId, option)));
        return categories;
    }
}
