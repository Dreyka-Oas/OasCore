package oas.dreyka.oascore.client;

import net.fabricmc.api.ClientModInitializer;
import oas.dreyka.oascore.client.entry.OasCommand;
import oas.dreyka.oascore.client.entry.PauseMenuButton;
import oas.dreyka.oascore.client.sync.ClientSync;
import oas.dreyka.oascore.config.ConfigRegistry;

public final class OasCoreClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ConfigRegistry registry = ConfigRegistry.global();
        ClientSync.register(registry);
        OasCommand.register(registry);
        PauseMenuButton.register(registry);
    }
}
