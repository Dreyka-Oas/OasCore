package oas.dreyka.oascore.client.screen.row.control;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.screen.RowHost;
import oas.dreyka.oascore.client.screen.ScreenTexts;
import oas.dreyka.oascore.client.screen.model.FlagTexts;
import oas.dreyka.oascore.client.screen.row.OptionRow;
import oas.dreyka.oascore.client.view.ButtonPress;
import oas.dreyka.oascore.client.view.TextButton;
import oas.dreyka.oascore.config.sync.payload.schema.OptionSchema;

/**
 * One line of a FlagsOption: a button per flag, red when blocked, green when let in, paler while the line has no flags of
 * its own and shows what it gets from its parent. A click on a pale button gives the line its own flags.
 */
public final class FlagsRow extends OptionRow {
    private static final int BUTTON_WIDTH = 46;
    private static final int GAP = 2;

    private final List<TextButton> buttons = new ArrayList<>();
    private String shown;

    public FlagsRow(RowHost host, String modId, OptionSchema option) {
        super(host, modId, option);
        for (int index = 0; index < option.choices().size(); index++) {
            int flag = index;
            buttons.add(new TextButton(BUTTON_WIDTH, CONTROL_HEIGHT, CommonComponents.EMPTY, new ButtonPress(() -> turn(option.choices().get(flag)),
                () -> CommonComponents.optionNameValue(ScreenTexts.optionName(modId, option), state(flag)))));
        }
        showValue(option.currentText());
    }

    @Override
    protected int controlsWidth() {
        return buttons.size() * (BUTTON_WIDTH + GAP) - GAP;
    }

    @Override
    protected List<AbstractWidget> controls() {
        return List.copyOf(buttons);
    }

    /** Each button is as wide as its own name asks, then they share what is left: every line has the same names, so columns line up. */
    @Override
    protected void placeControls(int x, int y, int width) {
        int[] names = buttons.stream().mapToInt(button -> host.getFont().width(button.getMessage())).toArray();
        int spare = (width + GAP - IntStream.of(names).sum()) / buttons.size() - GAP;
        int left = x;
        for (int index = 0; index < names.length; index++) {
            buttons.get(index).setPosition(left, y);
            buttons.get(index).setWidth(names[index] + spare);
            left += names[index] + spare + GAP;
        }
    }

    @Override
    protected void showValue(String text) {
        shown = text;
        Set<String> blocked = blocked();
        IntStream.range(0, buttons.size()).forEach(index -> {
            TextButton button = buttons.get(index);
            ChatFormatting color = color(blocked.contains(option().choices().get(index)));
            button.setMessage(ScreenTexts.choiceName(modId, option(), index).copy().withStyle(color));
            button.setTooltip(Tooltip.create(CommonComponents.joinLines(state(index), ScreenTexts.choiceTooltip(modId, option(), index))));
        });
    }

    @Override
    public void otherValueChanged() {
        showValue(shown);
    }

    private ChatFormatting color(boolean blocked) {
        if (FlagTexts.isInherited(shown)) {
            return blocked ? ChatFormatting.DARK_RED : ChatFormatting.GRAY;
        }
        return blocked ? ChatFormatting.RED : ChatFormatting.GREEN;
    }

    private Component state(int index) {
        boolean blocked = blocked().contains(option().choices().get(index));
        return CommonComponents.optionNameValue(ScreenTexts.choiceName(modId, option(), index),
            Component.translatable(blocked ? "oascore.screen.flags.blocked" : "oascore.screen.flags.allowed"));
    }

    private Set<String> blocked() {
        return FlagTexts.isInherited(shown)
            ? host.model().inheritedFlags(modId, option())
            : FlagTexts.blocked(shown, option().choices());
    }

    private void turn(String flag) {
        Set<String> flags = blocked().stream().collect(Collectors.toSet());
        if (!flags.remove(flag)) {
            flags.add(flag);
        }
        String text = FlagTexts.text(flags, option());
        showValue(text);
        submit(text);
    }
}
