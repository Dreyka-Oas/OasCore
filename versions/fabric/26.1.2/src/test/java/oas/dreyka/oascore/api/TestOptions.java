package oas.dreyka.oascore.api;

import oas.dreyka.oascore.config.ModSettings;

public final class TestOptions {
    private TestOptions() {
    }

    public static OasOptions wrap(ModSettings settings) {
        return new OasOptions(settings);
    }
}
