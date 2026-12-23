package oas.dreyka.oascore.client.screen.overlay;

import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.OptionList;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.ScreenContent;
import oas.dreyka.oascore.client.screen.ScreenLayout;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.screen.widget.popup.Popup;
import oas.dreyka.oascore.client.screen.widget.popup.PopupLayer;
import oas.dreyka.oascore.client.view.PointerHold;
import oas.dreyka.oascore.client.view.ViewScreen;
import oas.dreyka.oascore.client.view.Canvas;
import oas.dreyka.oascore.client.view.Click;
import oas.dreyka.oascore.client.view.KeyPress;
import oas.dreyka.oascore.client.view.Typed;

/** What lies above the list: the open popup, the status line and the refusals. */
public final class ScreenOverlay implements RowHost, PointerHold {
    private final ViewScreen screen;
    private final ScreenModel model;
    private final StatusBar status;
    private final PopupLayer popups = new PopupLayer();
    private final Supplier<OptionList> list;

    public ScreenOverlay(ViewScreen screen, ScreenModel model, ScreenContent content, Supplier<OptionList> list) {
        this.screen = screen;
        this.model = model;
        this.status = new StatusBar(content);
        this.list = list;
        screen.holds(this);
    }

    @Override
    public ScreenModel model() {
        return model;
    }

    @Override
    public Font getFont() {
        return Minecraft.getInstance().font;
    }

    @Override
    public int rowHeight() {
        return ScreenLayout.of(screen.width).rowHeight();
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
        popups.open(popup, screen.height);
    }

    @Override
    public void valueChanged() {
        list.get().valueChanged();
    }

    @Override
    public OptionRow liveRow(OptionRow sent) {
        return list.get().row(sent.modId(), sent.key()).orElse(sent);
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

    public void tick() {
        status.tick();
    }

    public void refresh() {
        OptionList shown = list.get();
        popups.refresh(open -> shown.row(open.modId(), open.key()).filter(shown::showsWhole).flatMap(row -> row.reopen(open)),
            screen.height);
        status.layout(screen.width, shown.rows().isEmpty());
    }

    public void extract(Canvas canvas, int pointerX, int mouseX, int mouseY) {
        status.extract(canvas, screen.height - ScreenLayout.BOTTOM + ScreenTexts.TEXT_HALF_HEIGHT, pointerX, mouseY);
        popups.extract(canvas, getFont(), mouseX, mouseY);
    }

    @Override
    public boolean drag(double mouseY) {
        return popups.drag(mouseY);
    }

    @Override
    public boolean release() {
        return popups.release();
    }

    public boolean click(Click click) {
        return popups.click(click.x(), click.y());
    }

    public boolean scroll(double mouseX, double mouseY, double amount) {
        return popups.scroll(mouseX, mouseY, amount);
    }

    public boolean keyPressed(KeyPress key) {
        return popups.keyPressed(key);
    }

    public boolean charTyped(Typed typed) {
        return popups.charTyped(typed);
    }
}
