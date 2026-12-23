package oas.dreyka.oascore.demo;

import java.util.List;
import java.util.stream.Stream;
import oas.dreyka.oascore.api.OasConfig;
import oas.dreyka.oascore.api.OasOptions;
import oas.dreyka.oascore.api.OptionGroup;
import oas.dreyka.oascore.api.option.BoolOption;
import oas.dreyka.oascore.api.option.ChoiceOption;
import oas.dreyka.oascore.api.option.DoubleOption;
import oas.dreyka.oascore.api.option.FlagLine;
import oas.dreyka.oascore.api.option.FlagsOption;
import oas.dreyka.oascore.api.option.IntOption;
import oas.dreyka.oascore.api.option.ListOption;
import oas.dreyka.oascore.api.option.TextOption;
import oas.dreyka.oascore.api.option.list.IdKind;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The settings of a mod that exists only to try every type of option, in the tests and by hand. */
public final class DemoOptions {
    public static final String MOD_ID = "oascore_demo";
    public static final OasOptions OPTIONS = OasConfig.define(MOD_ID)
        .rulesLevel(Integer.getInteger("oascore.demo.rulesLevel", 2));

    private static final OptionGroup GENERAL = OPTIONS.rules("general");
    public static final BoolOption ENABLED = GENERAL.bool("enabled", true);
    public static final IntOption SLEEP_DISTANCE = GENERAL.integer("sleepDistance", 48, 8, 256);
    public static final DoubleOption WAKE_CHANCE = GENERAL.decimal("wakeChance", 0.25, 0, 1);
    public static final ChoiceOption<SendMode> SEND_MODE = GENERAL.choice("sendMode", SendMode.GROUPED);

    private static final OptionGroup LIMITS = OPTIONS.rules("limits");
    public static final IntOption MAX_SLEEPERS = LIMITS.integer("maxSleepers", 64, 1, 512);
    public static final TextOption NAME_TAG = LIMITS.text("nameTag", "Sleepy", 16);
    public static final ListOption<String> BANNED_WORDS = LIMITS.textList("bannedWords", List.of("creeper"), 16);
    public static final ListOption<String> CALM_MOBS = LIMITS.idList("calmMobs", IdKind.ENTITY,
        List.of("zombie", "skeleton", "creeper", "spider", "husk"));
    public static final ListOption<String> SOFT_ITEMS = LIMITS.idList("softItems", IdKind.ITEM, List.of("white_wool", "feather"), 4);

    private static final String WAYS_CATEGORY = "ways";
    private static final String EVERYTHING = "everything";
    private static final OptionGroup WAYS = OPTIONS.rules(WAYS_CATEGORY);
    public static final FlagsOption<Way> MOB_WAYS = WAYS.flags("mobWays", Way.class,
        List.of(new FlagLine(EVERYTHING, "", MOD_ID + ".group." + EVERYTHING, WAYS_CATEGORY)),
        () -> Stream.of("creeper", "skeleton", "zombie")
            .map(id -> new FlagLine("minecraft:" + id, EVERYTHING, "entity.minecraft." + id, WAYS_CATEGORY))
            .toList());

    private static final OptionGroup DISPLAY = OPTIONS.display("display");
    public static final BoolOption SHOW_PARTICLES = DISPLAY.bool("showParticles", true);
    public static final IntOption PARTICLE_DENSITY = DISPLAY.integer("particleDensity", 50, 0, 100);
    public static final ChoiceOption<WakeSound> WAKE_SOUND = DISPLAY.choice("wakeSound", WakeSound.HARP);
    public static final ListOption<Integer> HIGHLIGHT_LEVELS = DISPLAY.integerList("highlightLevels", List.of(1, 5), 0, 100, 4);
    public static final IntOption TRAIL_LENGTH = DISPLAY.integer("trailLength", 8, 0, Integer.MAX_VALUE);
    public static final DoubleOption FADE_DELAY = DISPLAY.decimal("fadeDelay", 1.5, Double.NEGATIVE_INFINITY, 10);

    private static final OptionGroup MACHINE = OPTIONS.local("machine");
    public static final IntOption WORKER_THREADS = MACHINE.integer("workerThreads", 2, 1, 16);
    public static final ListOption<String> HIDDEN_NAMES = MACHINE.textList("hiddenNames", List.of(), 16);

    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private DemoOptions() {
    }

    /** Says in the log what the mod reads after each change, so a test can check the value that counts. */
    public static void register() {
        ENABLED.onChange(() -> LOGGER.info("demo enabled = {}", ENABLED.get()));
        SLEEP_DISTANCE.onChange(() -> LOGGER.info("demo sleepDistance = {}", SLEEP_DISTANCE.get()));
        SHOW_PARTICLES.onChange(() -> LOGGER.info("demo showParticles = {}", SHOW_PARTICLES.get()));
        WORKER_THREADS.onChange(() -> LOGGER.info("demo workerThreads = {}", WORKER_THREADS.get()));
        MOB_WAYS.onChange(() -> LOGGER.info("demo mobWays = {}", MOB_WAYS.get()));
        OasConfig.register(OPTIONS);
        LOGGER.info("demo started, sleepDistance = {}", SLEEP_DISTANCE.get());
    }

    public enum Way {
        NATURAL,
        SPAWNER,
        EGG,
        COMMAND
    }

    public enum SendMode {
        GROUPED,
        ONE_BY_ONE
    }

    public enum WakeSound {
        HARP,
        BASEDRUM,
        SNARE,
        HAT,
        BASS,
        FLUTE,
        BELL,
        GUITAR,
        CHIME,
        XYLOPHONE,
        IRON_XYLOPHONE,
        COW_BELL,
        DIDGERIDOO,
        BIT,
        BANJO,
        PLING,
        ZOMBIE,
        SKELETON,
        CREEPER,
        DRAGON,
        WITHER_SKELETON,
        PIGLIN
    }
}
