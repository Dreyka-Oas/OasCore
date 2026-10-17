package oas.dreyka.oascore.client.screen.overlay;

import java.util.Optional;
import java.util.function.Supplier;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.OptionList;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.ScreenContent;
import oas.dreyka.oascore.client.screen.ScreenLayout;
import oas.dreyka.oascore.client.screen.model.ScreenModel;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.screen.widget.popup.Popup;
import oas.dreyka.oascore.client.screen.widget.popup.PopupLayer;

public final class ScreenOverlay implements RowHost {
    private final Screen screen;
    private final ScreenModel model;
    private final StatusBar status;
    private final PopupLayer popups = new PopupLayer();
    private final Supplier<OptionList> list;

    public ScreenOverlay(Screen screen, ScreenModel model, ScreenContent content, Supplier<OptionList> list) {
        this.screen = screen;
        this.model = model;
        this.status = new StatusBar(content);
        this.list = list;
    }

    @Override
    public ScreenModel model() {
        return model;
    }

    @Override
    public Font getFont() {
        return screen.getFont();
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
        status.layout(screen.width, shown.children().isEmpty());
    }

    public void extract(GuiGraphicsExtractor graphics, int pointerX, int mouseX, int mouseY) {
        status.extract(graphics, screen.getFont(), screen.height - ScreenLayout.BOTTOM + 4, pointerX, mouseY);
        popups.extract(graphics, screen.getFont(), mouseX, mouseY);
    }

    public boolean click(MouseButtonEvent event) {
        return popups.click(event.x(), event.y());
    }

    public boolean scroll(double mouseX, double mouseY, double amount) {
        return popups.scroll(mouseX, mouseY, amount);
    }

    public boolean keyPressed(KeyEvent event) {
        return popups.keyPressed(event);
    }

    public boolean charTyped(CharacterEvent event) {
        return popups.charTyped(event);
    }
}
