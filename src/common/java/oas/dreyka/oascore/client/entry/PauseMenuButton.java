package oas.dreyka.oascore.client.entry;

import java.util.List;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import oas.dreyka.oascore.client.game.GameScreens;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.view.ButtonPress;
import oas.dreyka.oascore.client.view.IconButton;
import oas.dreyka.oascore.config.ConfigRegistry;

/** The button of the pause menu, left of the one that opens the options of the game. */
public final class PauseMenuButton {
    private static final String ICON = "oascore:icon/oas";
    private static final Component OPTIONS = Component.translatable("menu.options");
    private static final int SIZE = 20;
    private static final int ICON_SIZE = 16;
    private static final int GAP = 4;

    private PauseMenuButton() {
    }

    /**
     * The button to add to a screen that has just been laid out, if it is the pause menu. The pause without menu has no
     * options button, so nothing is added there.
     */
    public static Optional<IconButton> forScreen(Screen screen, List<AbstractWidget> widgets, ConfigRegistry registry) {
        if (!(screen instanceof PauseScreen) || !OpenRights.canOpen(Minecraft.getInstance(), registry)) {
            return Optional.empty();
        }
        return widgets.stream().filter(widget -> OPTIONS.equals(widget.getMessage())).findFirst()
            .map(options -> leftOf(options, screen));
    }

    private static IconButton leftOf(AbstractWidget options, Screen pause) {
        Component name = Component.translatable("oascore.pause.button");
        IconButton button = new IconButton(SIZE, new IconButton.Icon(ICON, ICON_SIZE), name,
            ButtonPress.readingItsMessage(name, () -> GameScreens.open(new ConfigScreen(pause, ""))));
        button.setPosition(options.getX() - SIZE - GAP, options.getY());
        return button;
    }
}
