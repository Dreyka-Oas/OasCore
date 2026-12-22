package oas.dreyka.oascore.config.fixture.settings;

import oas.dreyka.oascore.api.OasOptions;
import oas.dreyka.oascore.api.TestOptions;
import oas.dreyka.oascore.api.option.IntOption;
import oas.dreyka.oascore.config.ModSettings;

/** Settings with a rule and an option kept on one computer. */
public final class MachineSettings {
    public final IntOption speed;
    public final IntOption cpuThreads;

    public MachineSettings(ModSettings settings) {
        OasOptions options = TestOptions.wrap(settings);
        speed = options.rules("general").integer("speed", 3, 1, 10);
        cpuThreads = options.local("machine").integer("cpuThreads", 2, 1, 64);
    }
}
