package oas.dreyka.oascore.client.screen.row;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.widget.CommitBox;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.sync.payload.OptionSchema;

public abstract class OptionRow extends ListRow {
    public static final int CONTROL_WIDTH = 140;
    protected static final int NUMBER_LENGTH = 32;
    private static final int NAME_COLOR = 0xFFFFFFFF;
    private static final String ELLIPSIS = "...";
    private static final Component RESET = Component.translatable("oascore.screen.reset");

    protected final RowHost host;
    protected final String modId;
    private final Button reset;
    private OptionSchema option;
    private List<AbstractWidget> widgets = List.of();

    protected OptionRow(RowHost host, String modId, OptionSchema option) {
        this.host = host;
        this.modId = modId;
        this.option = option;
        this.reset = Button.builder(Component.literal("↺"), button -> submit(this.option.defaultText()))
            .size(20, 20)
            .tooltip(Tooltip.create(RESET))
            .createNarration(message -> AbstractWidget.wrapDefaultNarrationMessage(
                CommonComponents.optionNameValue(ScreenTexts.optionName(modId, this.option), RESET)))
            .build();
        updateReset();
    }

    protected abstract List<AbstractWidget> controls();

    protected abstract void placeControls(int x, int y);

    protected abstract void showValue(String text);

    protected void markRefused(boolean refused) {
    }

    public Optional<CommitBox> valueBox() {
        return Optional.empty();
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
    public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float a) {
        Font font = Minecraft.getInstance().font;
        int nameWidth = getContentWidth() - CONTROL_WIDTH - 32;
        String name = ScreenTexts.optionName(modId, option).getString();
        graphics.text(font, shortened(font, name, nameWidth), getContentX(), getContentYMiddle() - 4, NAME_COLOR);
        placeControls(getContentRight() - 24 - CONTROL_WIDTH, getContentYMiddle() - 10);
        reset.setPosition(getContentRight() - 20, getContentYMiddle() - 10);
        widgets().forEach(widget -> widget.extractRenderState(graphics, mouseX, mouseY, a));
        if (hovered && mouseX < getContentX() + nameWidth) {
            graphics.setTooltipForNextFrame(font, RowTooltip.lines(font, modId, option), mouseX, mouseY);
        }
    }

    protected void submit(String text) {
        try {
            host.model().editorFor(option).submit(modId, option.key(), text, this::receive);
        } catch (IllegalStateException notConnected) {
            markRefused(true);
            host.showRefusal(ScreenTexts.notSent(host.model().modName(modId), ScreenTexts.optionName(modId, option)));
        }
    }

    private void receive(EditOutcome outcome) {
        if (!outcome.isAccepted()) {
            markRefused(true);
            outcome.refusal().ifPresent(refusal -> host.showRefusal(
                ScreenTexts.refusal(host.model().modName(modId), ScreenTexts.optionName(modId, option), refusal)));
            return;
        }
        option = option.withCurrent(outcome.currentText());
        host.model().updateCurrent(modId, option.key(), outcome.currentText());
        showValue(outcome.currentText());
        markRefused(false);
        updateReset();
        host.clearRefusal();
    }

    private void updateReset() {
        reset.active = !option.currentText().equals(option.defaultText());
    }

    private List<AbstractWidget> widgets() {
        if (widgets.isEmpty()) {
            List<AbstractWidget> all = new ArrayList<>(controls());
            all.add(reset);
            widgets = List.copyOf(all);
        }
        return widgets;
    }

    private static String shortened(Font font, String text, int width) {
        if (font.width(text) <= width) {
            return text;
        }
        return font.plainSubstrByWidth(text, width - font.width(ELLIPSIS)) + ELLIPSIS;
    }
}
