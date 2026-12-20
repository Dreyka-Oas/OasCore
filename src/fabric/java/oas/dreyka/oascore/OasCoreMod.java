package oas.dreyka.oascore;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.ModTexts;
import oas.dreyka.oascore.config.sync.ServerSync;
import oas.dreyka.oascore.platform.ServerNetwork;

/** Entry on both sides, Fabric. */
public final class OasCoreMod implements ModInitializer {
    @Override
    public void onInitialize() {
        ServerSync sync = new ServerSync(ConfigRegistry.global(), ModTexts.fromLoader());
        ServerNetwork.register(sync::receive);
        ServerLifecycleEvents.SERVER_STARTING.register(sync::starting);
        ServerLifecycleEvents.SERVER_STARTED.register(sync::started);
        ServerLifecycleEvents.SERVER_STOPPED.register(sync::stopped);
        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> sync.joined(server, handler.player));
    }
}
