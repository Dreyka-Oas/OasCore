package oas.dreyka.oascore.client;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.Connection;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.client.event.ScreenEvent;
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
        FMLLoadCompleteEvent.getBus(loading.getModBusGroup()).addListener(event -> {
            event.enqueueWork(() -> ForgeScreens.addConfigButtons(registry));
        });
        ClientPlayerNetworkEvent.LoggingIn.BUS.addListener(event -> sync.connected(event.getConnection()));
        ClientPlayerNetworkEvent.LoggingOut.BUS.addListener(event -> left(sync, event.getConnection()));
        TickEvent.ClientTickEvent.Post.BUS.addListener(event -> ClientSync.tick());
        Runnable hint = SettingsHint.onTicks(registry);
        TickEvent.ClientTickEvent.Post.BUS.addListener(event -> hint.run());
        RegisterClientCommandsEvent.BUS.addListener(event -> registerCommand(event, registry));
        ScreenEvent.Init.Post.BUS.addListener(event -> ForgeScreens.addPauseButton(event, registry));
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
