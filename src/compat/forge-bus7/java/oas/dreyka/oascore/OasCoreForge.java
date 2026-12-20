package oas.dreyka.oascore;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerAboutToStartEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import oas.dreyka.oascore.client.OasCoreForgeClient;
import oas.dreyka.oascore.client.platform.PacketFromServer;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.ModTexts;
import oas.dreyka.oascore.config.sync.ServerSync;
import oas.dreyka.oascore.platform.Platform;
import oas.dreyka.oascore.platform.PlayerServer;
import oas.dreyka.oascore.platform.ServerNetwork;

/** Entry on both sides, Forge. */
@Mod("oascore")
public final class OasCoreForge {
    public OasCoreForge(FMLJavaModLoadingContext loading) {
        ServerSync sync = new ServerSync(ConfigRegistry.global(), ModTexts.fromLoader());
        // A dedicated server has no client classes, and never gets a packet meant for a client.
        PacketFromServer fromServer = Platform.isClient() ? OasCoreForgeClient.start(loading) : (connection, packet) -> { };
        ServerNetwork.register(sync::receive, fromServer);
        ServerAboutToStartEvent.BUS.addListener(event -> sync.starting(event.getServer()));
        ServerStartedEvent.BUS.addListener(event -> sync.started(event.getServer()));
        ServerStoppedEvent.BUS.addListener(event -> sync.stopped(event.getServer()));
        PlayerEvent.PlayerLoggedInEvent.BUS.addListener(event -> joined(sync, (ServerPlayer) event.getEntity()));
    }

    private static void joined(ServerSync sync, ServerPlayer player) {
        sync.joined(PlayerServer.of(player), player);
    }
}
