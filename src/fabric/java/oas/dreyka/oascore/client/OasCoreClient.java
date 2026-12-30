package oas.dreyka.oascore.client;

import java.util.List;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.gui.components.AbstractWidget;
import oas.dreyka.oascore.client.entry.OasCommand;
import oas.dreyka.oascore.client.entry.PauseMenuButton;
import oas.dreyka.oascore.client.entry.SettingsHint;
import oas.dreyka.oascore.client.platform.ClientNetwork;
import oas.dreyka.oascore.client.platform.ScreenWidgets;
import oas.dreyka.oascore.client.sync.ClientSync;
import oas.dreyka.oascore.config.ConfigRegistry;

/** Entry on the client, Fabric. */
public final class OasCoreClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ConfigRegistry registry = ConfigRegistry.global();
        ClientSync sync = new ClientSync(registry);
        ClientNetwork.register(sync::receive);
        ClientPlayConnectionEvents.INIT.register((handler, client) -> sync.connected(handler));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> sync.disconnected(handler));
        ClientTickEvents.END_CLIENT_TICK.register(client -> ClientSync.tick());
        Runnable hint = SettingsHint.onTicks(registry);
        ClientTickEvents.END_CLIENT_TICK.register(client -> hint.run());
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, context) ->
            dispatcher.register(OasCommand.tree(registry, FabricClientCommandSource::sendError)));
        ScreenEvents.AFTER_INIT.register((client, screen, width, height) -> {
            List<AbstractWidget> widgets = ScreenWidgets.of(screen);
            PauseMenuButton.forScreen(screen, widgets, registry).ifPresent(widgets::add);
        });
    }
}
