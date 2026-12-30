package oas.dreyka.oascore.client;

import java.util.List;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.commands.CommandSourceStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.common.NeoForge;
import oas.dreyka.oascore.client.entry.OasCommand;
import oas.dreyka.oascore.client.entry.PauseMenuButton;
import oas.dreyka.oascore.client.entry.SettingsHint;
import oas.dreyka.oascore.client.platform.PacketFromServer;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.client.sync.ClientSync;
import oas.dreyka.oascore.config.ConfigRegistry;

/** Entry on the client, NeoForge. */
public final class OasCoreNeoForgeClient {
    private OasCoreNeoForgeClient() {
    }

    public static PacketFromServer start(IEventBus modBus) {
        ConfigRegistry registry = ConfigRegistry.global();
        ClientSync sync = new ClientSync(registry);
        modBus.addListener((FMLLoadCompleteEvent event) -> event.enqueueWork(() -> addConfigButtons(registry)));
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingIn event) -> sync.connected(event.getConnection()));
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> {
            // Also fired with no connection, when the game leaves nothing.
            if (event.getConnection() != null) {
                sync.disconnected(event.getConnection());
            }
        });
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> ClientSync.tick());
        Runnable hint = SettingsHint.onTicks(registry);
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post event) -> hint.run());
        NeoForge.EVENT_BUS.addListener((RegisterClientCommandsEvent event) ->
            event.getDispatcher().register(OasCommand.tree(registry, CommandSourceStack::sendFailure)));
        NeoForge.EVENT_BUS.addListener((ScreenEvent.Init.Post event) -> addPauseButton(event, registry));
        return sync::receive;
    }

    private static void addPauseButton(ScreenEvent.Init.Post event, ConfigRegistry registry) {
        List<AbstractWidget> widgets = event.getListenersList().stream()
            .filter(AbstractWidget.class::isInstance).map(AbstractWidget.class::cast).toList();
        PauseMenuButton.forScreen(event.getScreen(), widgets, registry).ifPresent(event::addListener);
    }

    /** The button "Config" of the list of mods, for OasCore and for each mod whose options it holds. */
    private static void addConfigButtons(ConfigRegistry registry) {
        addConfigButton("oascore", "");
        registry.registered().forEach(settings -> addConfigButton(settings.modId(), settings.modId()));
    }

    private static void addConfigButton(String modId, String shownMod) {
        ModList.get().getModContainerById(modId)
            .filter(container -> container.getCustomExtension(IConfigScreenFactory.class).isEmpty())
            .ifPresent(container -> register(container, shownMod));
    }

    private static void register(ModContainer container, String shownMod) {
        IConfigScreenFactory factory = (mod, parent) -> new ConfigScreen(parent, shownMod);
        container.registerExtensionPoint(IConfigScreenFactory.class, factory);
    }
}
