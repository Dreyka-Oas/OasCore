package oas.dreyka.oascore.client;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.Connection;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import oas.dreyka.oascore.client.entry.OasCommand;
import oas.dreyka.oascore.client.entry.SettingsHint;
import oas.dreyka.oascore.client.platform.PacketFromServer;
import oas.dreyka.oascore.client.sync.ClientSync;
import oas.dreyka.oascore.config.ConfigRegistry;

/** Entry on the client, Forge. */
public final class OasCoreForgeClient {
    private OasCoreForgeClient() {
    }

    public static PacketFromServer start(FMLJavaModLoadingContext loading) {
        ConfigRegistry registry = ConfigRegistry.global();
        ClientSync sync = new ClientSync(registry);
        loading.getModEventBus().addListener((FMLLoadCompleteEvent event) ->
            event.enqueueWork(() -> ForgeScreens.addConfigButtons(registry)));
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingIn event) -> sync.connected(event.getConnection()));
        MinecraftForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut event) -> left(sync, event.getConnection()));
        Runnable hint = SettingsHint.onTicks(registry);
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent event) -> {
            if (event.phase == TickEvent.Phase.END) {
                ClientSync.tick();
                hint.run();
            }
        });
        MinecraftForge.EVENT_BUS.addListener((RegisterClientCommandsEvent event) -> registerCommand(event, registry));
        MinecraftForge.EVENT_BUS.addListener((ScreenEvent.Init.Post event) -> ForgeScreens.addPauseButton(event, registry));
        MinecraftForge.EVENT_BUS.addListener(ForgeChatLink::follow);
        return sync::receive;
    }

    private static void registerCommand(RegisterClientCommandsEvent event, ConfigRegistry registry) {
        event.getDispatcher().register(OasCommand.tree(registry, CommandSourceStack::sendFailure));
    }

    /** Also called with no connection, when the game leaves nothing. */
    private static void left(ClientSync sync, Connection connection) {
        if (connection != null) {
            sync.disconnected(connection);
        }
    }
}
