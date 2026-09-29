package oas.dreyka.oascore.client.screen;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.model.ModelSource;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.screen.widget.ChoicePopup;
import oas.dreyka.oascore.client.screen.widget.PopupLayer;
import oas.dreyka.oascore.client.sync.SchemaReceiver;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.sync.payload.RulesSchemaPayload;

public final class ConfigScreen extends Screen implements RowHost, SchemaReceiver {
    private static final int TOP = 48;
    private static final int BOTTOM = 52;
    private static final int TITLE_COLOR = 0xFFFFFFFF;
    private static final int STATUS_COLOR = 0xFFA0A0A0;
    private static final int REFUSAL_COLOR = 0xFFFF5555;
    private static final Component SEARCH_HINT = Component.translatable("oascore.screen.search");

    private final Screen parent;
    private final ScreenModel model;
    private final ScreenContent content;
    private final PopupLayer popups = new PopupLayer();
    private Optional<Component> refusal = Optional.empty();
    private EditBox search;
    private OptionList list;
    private ModColumn column;

    public ConfigScreen(Screen parent, String modId) {
        super(Component.translatable("oascore.screen.title"));
        this.parent = parent;
        this.model = ModelSource.open(Minecraft.getInstance(), ConfigRegistry.global());
        this.content = new ScreenContent(model, modId);
    }

    @Override
    protected void init() {
        search = addRenderableWidget(new EditBox(font, width / 2 - 100, 22, 200, 18, search, SEARCH_HINT));
        search.setResponder(text -> refresh());
        column = addRenderableWidget(new ModColumn(minecraft, this::selectMod, this::scrollTo));
        column.updateSizeAndPosition(ModColumn.WIDTH, height - TOP - BOTTOM, 8, TOP);
        list = addRenderableWidget(new OptionList(minecraft, this));
        list.updateSizeAndPosition(width - ModColumn.WIDTH - 24, height - TOP - BOTTOM, ModColumn.WIDTH + 16, TOP);
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
            .bounds(width / 2 - 100, height - 26, 200, 20).build());
        refresh();
    }

    @Override
    protected void setInitialFocus() {
        setInitialFocus(search);
    }

    public void scrollTo(String modId, String category) {
        list.scrollTo(modId, category);
    }

    @Override
    public void tick() {
        content.tick();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        super.extractRenderState(graphics, popups.isOpen() ? -1 : mouseX, mouseY, a);
        graphics.centeredText(font, title, width / 2, 8, TITLE_COLOR);
        int statusColor = refusal.isPresent() ? REFUSAL_COLOR : STATUS_COLOR;
        Component status = content.statusText(refusal, list.children().isEmpty());
        graphics.centeredText(font, status, width / 2, height - 42, statusColor);
        popups.extract(graphics, font, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return popups.click(event.x(), event.y()) || super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return (event.isEscape() && popups.close()) || super.keyPressed(event);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public ScreenModel model() {
        return model;
    }

    @Override
    public void showRefusal(Component text) {
        refusal = Optional.of(text);
    }

    @Override
    public void clearRefusal() {
        refusal = Optional.empty();
    }

    @Override
    public void openPopup(ChoicePopup popup) {
        popups.open(popup);
    }

    @Override
    public void acceptServerRules(RulesSchemaPayload payload) {
        model.acceptServer(payload);
        refresh();
    }

    public boolean showsRefusal() {
        return refusal.isPresent();
    }

    public Optional<OptionRow> row(String modId, String key) {
        return list.row(modId, key);
    }

    private void refresh() {
        refusal = Optional.empty();
        popups.close();
        search.setSuggestion(search.getValue().isEmpty() ? SEARCH_HINT.getString() : null);
        content.show(search.getValue(), column, list);
    }

    private void selectMod(String modId) {
        content.select(modId);
        search.setValue("");
    }
}
