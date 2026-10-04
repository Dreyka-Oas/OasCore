package oas.dreyka.oascore.client.screen.row;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.ScreenLayout;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.widget.CommitBox;
import oas.dreyka.oascore.client.screen.widget.Popup;
import oas.dreyka.oascore.client.screen.widget.ShortText;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

public abstract class OptionRow extends ListRow {
    public static final int CONTROL_WIDTH = 140;
    protected static final int NUMBER_LENGTH = 32;
    private static final int NAME_COLOR = 0xFFFFFFFF;
    private static final int CONTROL_HEIGHT = 20;
    private static final int HOVER_FILL = ScreenTexts.HIGHLIGHT_FILL;
    private static final int RESET_GAP = 4;
    private static final int RESET_ICON = 13;
    private static final Identifier RESET_SPRITE = Identifier.fromNamespaceAndPath("oascore", "widget/reset");

    protected final RowHost host;
    protected final String modId;
    private final Button reset;
    private final RowText text;
    private OptionSchema option;
    private List<AbstractWidget> widgets = List.of();
    private ShortText name = ShortText.whole("");

    protected OptionRow(RowHost host, String modId, OptionSchema option) {
        this.host = host;
        this.modId = modId;
        this.option = option;
        this.text = new RowText(modId, option);
        Component back = Component.translatable("oascore.screen.reset",
            ScreenTexts.value(modId, option, option.defaultText()));
        this.reset = SpriteIconButton.builder(back, button -> submit(this.option.defaultText()), true)
            .sprite(RESET_SPRITE, RESET_ICON, RESET_ICON)
            .size(CONTROL_HEIGHT, CONTROL_HEIGHT)
            .withTootip()
            .narration(message -> AbstractWidget.wrapDefaultNarrationMessage(
                CommonComponents.optionNameValue(ScreenTexts.optionName(modId, this.option), back)))
            .build();
        updateReset();
    }

    protected abstract List<AbstractWidget> controls();

    protected abstract void placeControls(int x, int y, int width);

    protected abstract void showValue(String text);

    protected void showRefused(String current) {
        showValue(current);
    }

    /** A refusal with its reason; empty when the edit could not be sent at all. */
    protected void showRefused(String current, Optional<Refusal> refusal) {
        showRefused(current);
    }

    public Optional<CommitBox> valueBox() {
        return Optional.empty();
    }

    /** Opens the row's popup again after the screen rebuilt its rows, in the place the previous one was. */
    public Optional<Popup> reopen(Popup previous) {
        return Optional.empty();
    }

    /** Sends an edit the row still holds back, before the row is dropped. */
    public void flush() {
    }

    public boolean cancelEdit() {
        return false;
    }

    public String modId() {
        return modId;
    }

    public String key() {
        return option.key();
    }

    protected OptionSchema option() {
        return option;
    }

    @Override
    public List<? extends GuiEventListener> children() {
        return widgets();
    }

    @Override
    public List<? extends NarratableEntry> narratables() {
        return widgets();
    }

    @Override
    public void setWidth(int width) {
        super.setWidth(width);
        name = text.name(ScreenLayout.nameWidth(getContentWidth()));
    }

    @Override
    public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
        Font font = Minecraft.getInstance().font;
        boolean stacked = ScreenLayout.stacks(getContentWidth());
        int controlsY = stacked ? getContentBottom() - CONTROL_HEIGHT : getContentYMiddle() - CONTROL_HEIGHT / 2;
        int nameY = stacked ? getContentY() + 1 : getContentYMiddle() - 4;
        if (hovered) {
            graphics.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), HOVER_FILL);
        }
        graphics.text(font, name.shown(), getContentX(), nameY, NAME_COLOR);
        int controlsX = stacked ? getContentX() : getContentRight() - ScreenLayout.CONTROLS_WIDTH;
        placeControls(controlsX, controlsY, getContentRight() - CONTROL_HEIGHT - RESET_GAP - controlsX);
        reset.setPosition(getContentRight() - CONTROL_HEIGHT, controlsY);
        for (AbstractWidget widget : widgets()) {
            widget.extractRenderState(graphics, mouseX, mouseY, a);
        }
        boolean overName = stacked ? mouseY < controlsY : mouseX < getContentX() + ScreenLayout.nameWidth(getContentWidth());
        if (hovered && overName) {
            graphics.setTooltipForNextFrame(font, text.tooltip(option), mouseX, mouseY);
        }
    }

    protected void submit(String text) {
        try {
            host.model().editorFor(option).submit(modId, option.key(), text, this::receive);
        } catch (IllegalStateException notConnected) {
            showRefused(option.currentText(), Optional.empty());
            host.showRefusal(ScreenTexts.notSent(host.model().modName(modId), ScreenTexts.optionName(modId, option)));
        }
    }

    private void receive(EditOutcome outcome) {
        if (outcome.isAccepted() || !outcome.currentText().isEmpty()) {
            option = option.withCurrent(outcome.currentText());
            host.model().updateCurrent(modId, option, outcome.currentText());
            updateReset();
        }
        if (outcome.isAccepted()) {
            showValue(outcome.currentText());
            host.clearRefusal();
            return;
        }
        showRefused(option.currentText(), outcome.refusal());
        outcome.refusal().ifPresent(refusal -> host.showRefusal(
            ScreenTexts.refusal(host.model().modName(modId), ScreenTexts.optionName(modId, option), refusal)));
    }

    private void updateReset() {
        reset.visible = !option.currentText().equals(option.defaultText());
        if (!reset.visible && getFocused() == reset) {
            setFocused(controls().getFirst());
        }
    }

    protected void controlsChanged() {
        widgets = List.of();
    }

    private List<AbstractWidget> widgets() {
        if (widgets.isEmpty()) {
            List<AbstractWidget> all = new ArrayList<>(controls());
            all.add(reset);
            widgets = List.copyOf(all);
        }
        return widgets;
    }
}
