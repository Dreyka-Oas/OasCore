package oas.dreyka.oascore.config.fixture.settings;

import java.util.List;
import oas.dreyka.oascore.api.TestOptions;
import oas.dreyka.oascore.api.option.FlagLine;
import oas.dreyka.oascore.api.option.FlagsOption;
import oas.dreyka.oascore.config.ModSettings;

/** Settings with an option made of lines of flags. */
public final class FlagSettings {
    public final ModSettings settings;
    public final FlagsOption<Way> rules;

    public FlagSettings(ModSettings settings) {
        this.settings = settings;
        this.rules = TestOptions.wrap(settings).rules("general").flags("rules", Way.class,
            List.of(new FlagLine("everything", "", "demo.group.everything", "groups"),
                new FlagLine("preset:monsters", "everything", "demo.group.monsters", "groups")),
            () -> List.of(new FlagLine("minecraft:zombie", "preset:monsters", "entity.minecraft.zombie", "mobs"),
                new FlagLine("minecraft:allay", "everything", "entity.minecraft.allay", "mobs")));
    }

    public static FlagSettings standalone() {
        return new FlagSettings(new ModSettings("flags"));
    }

    public enum Way {
        NATURAL,
        SPAWNER,
        EGG
    }
}
