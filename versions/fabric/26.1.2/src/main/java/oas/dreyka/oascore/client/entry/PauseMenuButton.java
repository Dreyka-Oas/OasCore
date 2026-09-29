package oas.dreyka.oascore.client.entry;

import java.util.List;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.config.ConfigRegistry;

public final class PauseMenuButton {
    private static final Identifier ICON = Identifier.fromNamespaceAndPath("oascore", "icon/oas");
    private static final Component OPTIONS = Component.translatable("menu.options");
    private static final int SIZE = 20;
    private static final int ICON_SIZE = 16;
    private static final int GAP = 4;

    private PauseMenuButton() {
    }

    public static void register(ConfigRegistry registry) {
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            if (screen instanceof PauseScreen pause && pause.showsPauseMenu() && OpenRights.canOpen(client, registry)) {
                addNextToOptions(screen);
            }
        });
    }

    private static void addNextToOptions(Screen screen) {
        List<AbstractWidget> widgets = Screens.getWidgets(screen);
        widgets.stream()
            .filter(widget -> OPTIONS.equals(widget.getMessage()))
            .findFirst()
            .ifPresent(options -> widgets.add(button(screen, options)));
    }

    private static SpriteIconButton button(Screen screen, AbstractWidget options) {
        SpriteIconButton button = SpriteIconButton.builder(Component.translatable("oascore.pause.button"),
                pressed -> Minecraft.getInstance().setScreen(new ConfigScreen(screen, "")), true)
            .size(SIZE, SIZE)
            .sprite(ICON, ICON_SIZE, ICON_SIZE)
            .withTootip()
            .build();
        button.setPosition(options.getX() - SIZE - GAP, options.getY());
        return button;
    }
}
