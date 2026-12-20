package oas.dreyka.oascore;

import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import oas.dreyka.oascore.client.OasCoreNeoForgeClient;
import oas.dreyka.oascore.client.platform.PacketFromServer;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.ModTexts;
import oas.dreyka.oascore.config.sync.ServerSync;
import oas.dreyka.oascore.platform.Platform;
import oas.dreyka.oascore.platform.PlayerServer;
import oas.dreyka.oascore.platform.ServerNetwork;

/** Entry on both sides, NeoForge. */
@Mod("oascore")
public final class OasCoreNeoForge {
    public OasCoreNeoForge(IEventBus modBus) {
        ServerSync sync = new ServerSync(ConfigRegistry.global(), ModTexts.fromLoader());
        // A dedicated server has no client classes, and never gets a packet meant for a client.
        PacketFromServer fromServer = Platform.isClient() ? OasCoreNeoForgeClient.start(modBus) : (connection, packet) -> { };
        modBus.addListener((RegisterPayloadHandlersEvent event) -> ServerNetwork.register(event, sync::receive, fromServer));
        NeoForge.EVENT_BUS.addListener((ServerAboutToStartEvent event) -> sync.starting(event.getServer()));
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent event) -> sync.started(event.getServer()));
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent event) -> sync.stopped(event.getServer()));
        NeoForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent event) -> {
            ServerPlayer player = (ServerPlayer) event.getEntity();
            sync.joined(PlayerServer.of(player), player);
        });
    }
}
