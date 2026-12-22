package oas.dreyka.oascore.config.fixture.settings;

import oas.dreyka.oascore.config.ModSettings;

import oas.dreyka.oascore.api.OasOptions;
import oas.dreyka.oascore.api.OptionGroup;
import oas.dreyka.oascore.api.TestOptions;
import oas.dreyka.oascore.api.option.BoolOption;
import oas.dreyka.oascore.api.option.ChoiceOption;
import oas.dreyka.oascore.api.option.DoubleOption;
import oas.dreyka.oascore.api.option.IntOption;
import oas.dreyka.oascore.api.option.TextOption;

/** The settings most tests work on. */
public final class DemoSettings {
    public final ModSettings settings;
    public final BoolOption enabled;
    public final IntOption sleepDistance;
    public final DoubleOption wakeChance;
    public final ChoiceOption<Mode> sendMode;
    public final IntOption maxSleepers;
    public final TextOption nameTag;
    public final BoolOption showParticles;

    public DemoSettings(ModSettings settings) {
        this.settings = settings;
        OasOptions options = TestOptions.wrap(settings);
        OptionGroup general = options.rules("general");
        enabled = general.bool("enabled", true);
        sleepDistance = general.integer("sleepDistance", 48, 8, 256);
        wakeChance = general.decimal("wakeChance", 0.25, 0, 1);
        sendMode = general.choice("sendMode", Mode.GROUPED);
        OptionGroup limits = options.rules("limits");
        maxSleepers = limits.integer("maxSleepers", 64, 1, 512).renamedFrom("sleeperCap");
        nameTag = limits.text("nameTag", "Sleepy", 16);
        showParticles = options.display("display").bool("showParticles", true);
    }

    public static DemoSettings standalone() {
        return new DemoSettings(new ModSettings("demo"));
    }

    public enum Mode {
        GROUPED,
        SINGLE
    }
}
