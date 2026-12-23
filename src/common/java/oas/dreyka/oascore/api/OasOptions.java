package oas.dreyka.oascore.api;

import oas.dreyka.oascore.api.option.Option;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.Setting;

/** The settings of one mod, declared by category and side. */
public final class OasOptions {
    private final ModSettings settings;

    OasOptions(ModSettings settings) {
        this.settings = settings;
    }

    public String modId() {
        return settings.modId();
    }

    /**
     * Changes a setting from the code of its mod, a command for instance: limits checked, file saved, players told, as from
     * the screen. A rule is changed on the server thread. False when the value is refused or could not be saved.
     */
    public <T> boolean set(Option<T> option, T value) {
        Setting<?> setting = settings.find(option.key()).filter(found -> found.option() == option)
            .orElseThrow(() -> new IllegalArgumentException(option.key() + " is not a setting of " + modId()));
        return ConfigRegistry.global().edit(modId(), option.key(), option.format(value), setting.side()).isAccepted();
    }

    /**
     * Operator level a player of a server needs to see and change the rules of this mod in the settings screen: 2, the
     * default, to 4. For a mod whose rules open rights to others. Called before register.
     */
    public OasOptions rulesLevel(int level) {
        settings.rulesLevel(level);
        return this;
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
