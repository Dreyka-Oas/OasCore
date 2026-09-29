package oas.dreyka.oascore.client.screen;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

public final class ModColumn extends ObjectSelectionList<ModColumn.Item> {
    public static final int WIDTH = 130;
    private static final int ITEM_HEIGHT = 20;
    private static final int NAME_COLOR = 0xFFFFFFFF;
    private static final int CATEGORY_COLOR = 0xFFB8B8B8;

    private final Consumer<String> onMod;
    private final BiConsumer<String, String> onCategory;

    public ModColumn(Minecraft minecraft, Consumer<String> onMod, BiConsumer<String, String> onCategory) {
        super(minecraft, WIDTH, 0, 0, ITEM_HEIGHT);
        this.onMod = onMod;
        this.onCategory = onCategory;
    }

    @Override
    public int getRowWidth() {
        return WIDTH - 12;
    }

    public void showMods(ScreenModel model, String selectedMod) {
        List<Item> items = new ArrayList<>();
        for (String modId : model.modIds()) {
            items.add(new ModItem(modId, model.modName(modId)));
            if (modId.equals(selectedMod)) {
                categories(model, modId).forEach((category, title) ->
                    items.add(new CategoryItem(modId, category, title)));
            }
        }
        replaceEntries(items);
        items.stream().filter(item -> item.isMod(selectedMod)).findFirst().ifPresent(this::setSelected);
    }

    public void showMatches(ScreenModel model, Map<String, List<OptionSchema>> found) {
        replaceEntries(found.entrySet().stream()
            .<Item>map(entry -> new ModItem(entry.getKey(),
                model.modName(entry.getKey()) + " (" + entry.getValue().size() + ")"))
            .toList());
    }

    private static Map<String, Component> categories(ScreenModel model, String modId) {
        Map<String, Component> categories = new LinkedHashMap<>();
        model.options(modId).forEach(option ->
            categories.putIfAbsent(option.category(), ScreenTexts.categoryTitle(modId, option)));
        return categories;
    }

    public abstract static class Item extends ObjectSelectionList.Entry<Item> {
        protected boolean isMod(String modId) {
            return false;
        }
    }

    private final class ModItem extends Item {
        private final String modId;
        private final String label;

        private ModItem(String modId, String label) {
            this.modId = modId;
            this.label = label;
        }

        @Override
        protected boolean isMod(String candidate) {
            return modId.equals(candidate);
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
            ModIcons.draw(graphics, modId, getContentX(), getContentYMiddle() - ModIcons.SIZE / 2);
            int textX = getContentX() + ModIcons.SIZE + 4;
            String shown = minecraft.font.plainSubstrByWidth(label, getContentRight() - textX);
            graphics.text(minecraft.font, shown, textX, getContentYMiddle() - 4, NAME_COLOR);
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            onMod.accept(modId);
            return false;
        }

        @Override
        public Component getNarration() {
            return Component.literal(label);
        }
    }

    private final class CategoryItem extends Item {
        private final String modId;
        private final String category;
        private final Component title;

        private CategoryItem(String modId, String category, Component title) {
            this.modId = modId;
            this.category = category;
            this.title = title;
        }

        @Override
        public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
            graphics.text(minecraft.font, title, getContentX() + 10, getContentYMiddle() - 4, CATEGORY_COLOR);
        }

        @Override
        public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
            onCategory.accept(modId, category);
            return false;
        }

        @Override
        public Component getNarration() {
            return title;
        }
    }
}
