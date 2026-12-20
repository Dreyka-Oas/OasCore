package oas.dreyka.oascore.api;

import oas.dreyka.oascore.config.ModSettings;

public final class OasOptions {
    private final ModSettings settings;

    OasOptions(ModSettings settings) {
        this.settings = settings;
    }

    public String modId() {
        return settings.modId();
    }

    public OptionGroup rules(String category) {
        return new OptionGroup(category, Side.RULES, settings);
    }

    public OptionGroup display(String category) {
        return new OptionGroup(category, Side.DISPLAY, settings);
    }

    public OptionGroup local(String category) {
        return new OptionGroup(category, Side.LOCAL, settings);
    }
}
