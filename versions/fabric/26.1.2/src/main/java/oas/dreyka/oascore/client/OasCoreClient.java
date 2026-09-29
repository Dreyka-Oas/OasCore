package oas.dreyka.oascore.client;

import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.client.sync.ClientSync;
import oas.dreyka.oascore.config.ConfigRegistry;

public final class OasCoreClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ConfigRegistry registry = ConfigRegistry.global();
        registry.useExecutor(Side.DISPLAY, task -> Minecraft.getInstance().execute(task));
        ClientSync.register(registry);
    }
}
