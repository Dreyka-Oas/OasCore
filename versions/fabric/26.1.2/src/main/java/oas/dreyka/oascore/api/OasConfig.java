package oas.dreyka.oascore.api;

import oas.dreyka.oascore.config.ConfigRegistry;

public final class OasConfig {
    private OasConfig() {
    }

    public static OasOptions define(String modId) {
        return new OasOptions(ConfigRegistry.global().define(modId));
    }

    public static void register(OasOptions options) {
        ConfigRegistry.global().register(options.modId());
    }
}
