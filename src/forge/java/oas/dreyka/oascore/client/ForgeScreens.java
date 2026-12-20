package oas.dreyka.oascore.client;

import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraftforge.client.ConfigScreenHandler.ConfigScreenFactory;
import net.minecraftforge.client.event.ScreenEvent;
import oas.dreyka.oascore.client.entry.PauseMenuButton;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.platform.LoaderCalls;

/** The two places of the game that lead to the settings screen, besides the command. */
final class ForgeScreens {
    private ForgeScreens() {
    }

    static void addPauseButton(ScreenEvent.Init.Post event, ConfigRegistry registry) {
        List<AbstractWidget> widgets = event.getListenersList().stream()
            .filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast).toList();
        PauseMenuButton.forScreen(event.getScreen(), widgets, registry).ifPresent(event::addListener);
    }

    /** The button "Config" of the list of mods, for OasCore and for each mod whose options it holds. */
    static void addConfigButtons(ConfigRegistry registry) {
        addConfigButton("oascore", "");
        registry.registered().forEach(settings -> addConfigButton(settings.modId(), settings.modId()));
    }

    private static void addConfigButton(String modId, String shownMod) {
        LoaderCalls.container(modId)
            .filter(container -> container.getCustomExtension(ConfigScreenFactory.class).isEmpty())
            .ifPresent(container -> container.registerExtensionPoint(ConfigScreenFactory.class,
                () -> new ConfigScreenFactory((game, parent) -> new ConfigScreen(parent, shownMod))));
    }
}
