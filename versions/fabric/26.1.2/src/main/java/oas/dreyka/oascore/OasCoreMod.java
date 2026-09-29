package oas.dreyka.oascore;

import net.fabricmc.api.ModInitializer;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.ModTexts;
import oas.dreyka.oascore.config.sync.ServerSync;

public final class OasCoreMod implements ModInitializer {
    @Override
    public void onInitialize() {
        ServerSync.register(ConfigRegistry.global(), ModTexts.fromLoader());
    }
}
