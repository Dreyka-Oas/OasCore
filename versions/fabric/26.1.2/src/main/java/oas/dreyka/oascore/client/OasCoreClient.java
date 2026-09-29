package oas.dreyka.oascore.client;

import net.fabricmc.api.ClientModInitializer;
import oas.dreyka.oascore.client.sync.ClientSync;
import oas.dreyka.oascore.config.ConfigRegistry;

public final class OasCoreClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientSync.register(ConfigRegistry.global());
    }
}
