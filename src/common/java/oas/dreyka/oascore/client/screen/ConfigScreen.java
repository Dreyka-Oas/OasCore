package oas.dreyka.oascore.client.screen;

import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.game.GameScreens;
import oas.dreyka.oascore.client.screen.column.ColumnHooks;
import oas.dreyka.oascore.client.screen.column.ModColumn;
import oas.dreyka.oascore.client.screen.model.ModelSource;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.overlay.ScreenOverlay;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.sync.SchemaReceiver;
import oas.dreyka.oascore.client.view.ButtonPress;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.Click;
import oas.dreyka.oascore.client.view.KeyPress;
import oas.dreyka.oascore.client.view.TextButton;
import oas.dreyka.oascore.client.view.Typed;
import oas.dreyka.oascore.client.view.ViewBox;
import oas.dreyka.oascore.client.view.ViewScreen;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.sync.payload.RulesSchemaPayload;

public final class ConfigScreen extends ViewScreen implements SchemaReceiver {
    private static final Component SEARCH_HINT = Component.translatable("oascore.screen.search");
    private static final int TITLE_Y = 7;
    private static final int SEARCH_Y = 19;
    private static final int DONE_FROM_BOTTOM = 26;
    private static final int TITLE_COLOR = 0xFFFFFFFF;
    private static final int SEPARATOR_COLOR = 0x33FFFFFF;

    private final Screen parent;
    private final ScreenModel model;
    private final ScreenContent content;
    private final ScreenOverlay overlay;
    private ViewBox search;
    private OptionList list;
    private ModColumn column;

    public ConfigScreen(Screen parent, String modId) {
        super(Component.translatable("oascore.screen.title"));
        this.parent = parent;
        this.model = ModelSource.open(Minecraft.getInstance(), ConfigRegistry.global());
        this.content = new ScreenContent(model, modId);
        this.overlay = new ScreenOverlay(this, model, content, () -> list);
    }

    @Override
    protected void build() {
        double scroll = 0;
        String typed = "";
        if (list != null) {
            list.flush();
            scroll = list.scroll();
            typed = search.getValue();
        }
        search = addRenderableWidget(new ViewBox(font, ScreenLayout.WIDE_WIDGET, ScreenLayout.WIDGET_HEIGHT, SEARCH_HINT));
        search.setPosition((width - ScreenLayout.WIDE_WIDGET) / 2, SEARCH_Y);
        search.setValue(typed);
        search.setResponder(text -> refresh(0));
        ScreenLayout layout = ScreenLayout.of(width);
        column = addRenderableWidget(new ModColumn(layout.columnWidth(), new ColumnHooks(font::width, this::selectMod,
            (modId, category) -> list.scrollTo(modId, category),
            (modId, category) -> list.showsSection(modId, category))));
        column.place(0, ScreenLayout.TOP, layout.columnWidth(), layout.listHeight(height));
        list = addRenderableWidget(new OptionList(overlay));
        list.place(layout.listX(), ScreenLayout.TOP, layout.listWidth(), layout.listHeight(height));
        TextButton done = addRenderableWidget(new TextButton(ScreenLayout.WIDE_WIDGET, ScreenLayout.WIDGET_HEIGHT, CommonComponents.GUI_DONE,
            ButtonPress.readingItsMessage(CommonComponents.GUI_DONE, this::onClose)));
        done.setPosition((width - ScreenLayout.WIDE_WIDGET) / 2, height - DONE_FROM_BOTTOM);
        refresh(scroll);
    }

    @Override
    protected Optional<GuiEventListener> firstFocus() {
        return Optional.of(search);
    }

    @Override
    public void tick() {
        overlay.tick();
    }

    @Override
    protected boolean hidesPointer() {
        return overlay.showsPopup();
    }

    @Override
    protected void draw(Canvas canvas, int mouseX, int mouseY) {
        canvas.centered(font, title, width / 2, TITLE_Y, TITLE_COLOR);
        canvas.fill(column.getX() + column.getWidth(), ScreenLayout.TOP, list.getX(), height - ScreenLayout.BOTTOM, SEPARATOR_COLOR);
        overlay.extract(canvas, hidesPointer() ? -1 : mouseX, mouseX, mouseY);
    }

    @Override
    protected boolean takesClick(Click click) {
        return overlay.click(click);
    }

    @Override
    protected boolean takesScroll(double mouseX, double mouseY, double amount) {
        return overlay.scroll(mouseX, mouseY, amount);
    }

    @Override
    protected boolean takesKey(KeyPress key) {
        return overlay.keyPressed(key) || key.isEscape() && cancelEdit();
    }

    @Override
    protected boolean takesText(Typed typed) {
        return overlay.charTyped(typed);
    }

    private boolean cancelEdit() {
        return getFocused() == list && list.focusedRow().filter(OptionRow::cancelEdit).isPresent();
    }

    @Override
    public void onClose() {
        GameScreens.open(parent);
    }

    @Override
    public void removed() {
        list.flush();
        dropFocus();
    }

    public ScreenModel model() {
        return model;
    }

    @Override
    public void acceptServerRules(RulesSchemaPayload payload) {
        model.acceptServer(payload);
        refresh(list.scroll());
    }

    public String selectedMod() {
        return content.selectedMod();
    }

    public ScreenOverlay overlay() {
        return overlay;
    }

    private void refresh(double scroll) {
        overlay.clearRefusal();
        search.setSuggestion(search.getValue().isEmpty() ? SEARCH_HINT.getString() : null);
        content.show(search.getValue(), column, list);
        list.scrollTo(scroll);
        overlay.refresh();
    }

    private void selectMod(String modId) {
        content.select(modId);
        search.setValue("");
    }
}
