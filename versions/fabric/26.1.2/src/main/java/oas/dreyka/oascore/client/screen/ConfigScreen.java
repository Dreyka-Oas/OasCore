package oas.dreyka.oascore.client.screen;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.CommonColors;
import oas.dreyka.oascore.client.screen.column.ModColumn;
import oas.dreyka.oascore.client.screen.model.ModelSource;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.screen.widget.popup.Popup;
import oas.dreyka.oascore.client.screen.widget.popup.PopupLayer;
import oas.dreyka.oascore.client.sync.SchemaReceiver;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.sync.payload.RulesSchemaPayload;

public final class ConfigScreen extends Screen implements RowHost, SchemaReceiver {
    private static final Component SEARCH_HINT = Component.translatable("oascore.screen.search");
    private static final int TITLE_Y = 7;
    private static final int SEARCH_Y = 19;
    private static final int SEPARATOR_COLOR = 0x33FFFFFF;

    private final Screen parent;
    private final ScreenModel model;
    private final ScreenContent content;
    private final PopupLayer popups = new PopupLayer();
    private final StatusBar status;
    private EditBox search;
    private OptionList list;
    private ModColumn column;

    public ConfigScreen(Screen parent, String modId) {
        super(Component.translatable("oascore.screen.title"));
        this.parent = parent;
        this.model = ModelSource.open(Minecraft.getInstance(), ConfigRegistry.global());
        this.content = new ScreenContent(model, modId);
        this.status = new StatusBar(content);
    }

    @Override
    protected void init() {
        double scroll = 0;
        if (list != null) {
            list.flush();
            scroll = list.scrollAmount();
        }
        search = addRenderableWidget(new EditBox(font, width / 2 - 100, SEARCH_Y, 200, 20, search, SEARCH_HINT));
        search.setResponder(text -> refresh(0));
        ScreenLayout layout = ScreenLayout.of(width);
        column = addRenderableWidget(new ModColumn(minecraft, layout.columnWidth(), this::selectMod,
            (modId, category) -> list.scrollTo(modId, category),
            (modId, category) -> list.showsSection(modId, category)));
        column.updateSizeAndPosition(layout.columnWidth(), layout.listHeight(height), 0, ScreenLayout.TOP);
        list = addRenderableWidget(new OptionList(minecraft, this, layout.rowHeight()));
        list.updateSizeAndPosition(layout.listWidth(), layout.listHeight(height), layout.listX(), ScreenLayout.TOP);
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, done -> onClose()).bounds(width / 2 - 100, height - 26, 200, 20).build());
        refresh(scroll);
    }

    @Override
    protected void setInitialFocus() {
        setInitialFocus(search);
    }

    @Override
    public void tick() {
        status.tick();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        int pointerX = popups.isOpen() ? -1 : mouseX;
        super.extractRenderState(graphics, pointerX, mouseY, a);
        graphics.centeredText(font, title, width / 2, TITLE_Y, CommonColors.WHITE);
        graphics.fill(column.getRight(), ScreenLayout.TOP, list.getX(), height - ScreenLayout.BOTTOM, SEPARATOR_COLOR);
        status.extract(graphics, font, height - ScreenLayout.BOTTOM + 4, pointerX, mouseY);
        popups.extract(graphics, font, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        return popups.click(event.x(), event.y()) || super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        return popups.scroll(mouseX, mouseY, scrollY) || super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        return popups.keyPressed(event) || event.isEscape() && cancelEdit() || super.keyPressed(event);
    }

    @Override
    public boolean charTyped(CharacterEvent event) {
        return popups.charTyped(event) || super.charTyped(event);
    }

    private boolean cancelEdit() {
        return getFocused() == list && list.getFocused() instanceof OptionRow row && row.cancelEdit();
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public void removed() {
        list.flush();
        clearFocus();
    }

    @Override
    public ScreenModel model() {
        return model;
    }

    @Override
    public void showRefusal(Component text) {
        status.show(text);
    }

    @Override
    public void clearRefusal() {
        status.clear();
    }

    @Override
    public void openPopup(Popup popup) {
        popups.open(popup, height);
    }

    @Override
    public OptionRow liveRow(OptionRow sent) {
        return list.row(sent.modId(), sent.key()).orElse(sent);
    }

    @Override
    public void acceptServerRules(RulesSchemaPayload payload) {
        model.acceptServer(payload);
        refresh(list.scrollAmount());
    }

    public String selectedMod() {
        return content.selectedMod();
    }

    public boolean showsRefusal() {
        return status.showsRefusal();
    }

    public String statusText() {
        return status.text();
    }

    public boolean showsPopup() {
        return popups.isOpen();
    }

    public Optional<Popup> popup() {
        return popups.current();
    }

    private void refresh(double scroll) {
        status.clear();
        search.setSuggestion(search.getValue().isEmpty() ? SEARCH_HINT.getString() : null);
        content.show(search.getValue(), column, list);
        list.setScrollAmount(scroll);
        popups.refresh(open -> list.row(open.modId(), open.key()).filter(list::showsWhole).flatMap(row -> row.reopen(open)),
            height);
        status.layout(width, list.children().isEmpty());
    }

    private void selectMod(String modId) {
        content.select(modId);
        search.setValue("");
    }
}
