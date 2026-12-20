package oas.dreyka.oascore;

import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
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
    public OasCoreForge() {
        FMLJavaModLoadingContext loading = FMLJavaModLoadingContext.get();
        ServerSync sync = new ServerSync(ConfigRegistry.global(), ModTexts.fromLoader());
        // A dedicated server has no client classes, and never gets a packet meant for a client.
        PacketFromServer fromServer = Platform.isClient() ? OasCoreForgeClient.start(loading) : (connection, packet) -> { };
        ServerNetwork.register(sync::receive, fromServer);
        MinecraftForge.EVENT_BUS.addListener((ServerAboutToStartEvent event) -> sync.starting(event.getServer()));
        MinecraftForge.EVENT_BUS.addListener((ServerStartedEvent event) -> sync.started(event.getServer()));
        MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> sync.stopped(event.getServer()));
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> joined(sync, (ServerPlayer) event.getEntity()));
    }

    private static void joined(ServerSync sync, ServerPlayer player) {
        sync.joined(PlayerServer.of(player), player);
    }
}
