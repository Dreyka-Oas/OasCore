package oas.dreyka.oascore.config;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executor;
import java.util.function.Function;
import java.util.regex.Pattern;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.io.ConfigPaths;
import oas.dreyka.oascore.config.io.LoadReport;
import oas.dreyka.oascore.config.storage.ConfigHome;
import oas.dreyka.oascore.config.storage.ConfigLoad;
import oas.dreyka.oascore.config.storage.ConfigSave;
import oas.dreyka.oascore.config.watch.BrokenFile;
import oas.dreyka.oascore.config.watch.HandEdits;
import oas.dreyka.oascore.config.watch.OwnWrites;

public final class ConfigRegistry implements AutoCloseable {
    private static final Pattern MOD_ID = Pattern.compile("[a-z][a-z0-9_-]{1,63}");

    private final Function<String, ConfigHome> homeLookup;
    private final OwnWrites ownWrites = new OwnWrites();
    private final HandEdits handEdits = new HandEdits(ownWrites);
    private final ConfigEvents events = new ConfigEvents();
    private final ConfigSave save;
    private final ConfigLoad load;
    private final Map<String, ModSettings> defined = new ConcurrentHashMap<>();
    private final List<String> registered = new CopyOnWriteArrayList<>();
    private volatile ConfigHome home;

    public ConfigRegistry(Path oasRoot, boolean client, Clock clock, ModTexts texts) {
        this(modId -> new ConfigHome(oasRoot, client), clock, texts);
    }

    private ConfigRegistry(Function<String, ConfigHome> homeLookup, Clock clock, ModTexts texts) {
        this.homeLookup = homeLookup;
        this.save = new ConfigSave(clock, ownWrites);
        this.load = new ConfigLoad(clock, save, texts);
    }

    public static ConfigRegistry global() {
        return Global.REGISTRY;
    }

    public ModSettings define(String modId) {
        if (!MOD_ID.matcher(modId).matches()) {
            throw new IllegalArgumentException(modId + " is not a mod id");
        }
        ModSettings settings = new ModSettings(modId);
        if (defined.putIfAbsent(modId, settings) != null) {
            throw new IllegalStateException(modId + " defines its options twice");
        }
        return settings;
    }

    public synchronized void register(String modId) {
        ModSettings settings = defined.get(modId);
        if (settings == null || registered.contains(modId)) {
            throw new IllegalStateException(modId + " must be defined once, then registered once");
        }
        if (home == null) {
            home = homeLookup.apply(modId);
        }
        settings.checkFormerKeys();
        settings.seal();
        ConfigPaths paths = ConfigPaths.of(home.oasRoot(), modId);
        List<Side> sides = Arrays.stream(Side.values())
            .filter(settings::hasSide)
            .filter(side -> home.client() || side != Side.DISPLAY)
            .toList();
        for (Side side : sides) {
            load.load(paths, settings, side);
            handEdits.track(paths.file(side), side, () -> reload(settings, paths, side));
        }
        registered.add(modId);
        if (!sides.isEmpty()) {
            load.explain(paths, settings, sides);
            handEdits.watch(paths.directory());
        }
    }

    public List<ModSettings> registered() {
        return registered.stream().map(defined::get).toList();
    }

    public Optional<ModSettings> find(String modId) {
        return registered.contains(modId) ? Optional.of(defined.get(modId)) : Optional.empty();
    }

    public Optional<LoadReport> lastRulesReport(String modId) {
        return load.lastRulesReport(modId);
    }

    public EditOutcome edit(String modId, String key, String text, Side side) {
        EditKey target = EditKey.of(key);
        Optional<ModSettings> settings = find(modId);
        Optional<Setting<?>> setting = settings.flatMap(found -> found.find(target.option())).filter(found -> found.side() == side);
        if (setting.isEmpty()) {
            return EditOutcome.refused("", Refusal.of(Refusal.Reason.UNKNOWN_OPTION));
        }
        ModSettings owner = settings.get();
        Path file = ConfigPaths.of(home.oasRoot(), modId).file(side);
        return setting.get().submit(target.part(), text, () -> save.upToDate(file), changed -> saveEdit(owner, side, changed));
    }

    public ConfigEvents events() {
        return events;
    }

    public void useExecutor(Side side, Executor executor) {
        handEdits.useExecutor(side, executor);
    }

    @Override
    public void close() throws IOException {
        handEdits.close();
    }

    private boolean saveEdit(ModSettings settings, Side side, boolean changed) {
        boolean saved = save.save(ConfigPaths.of(home.oasRoot(), settings.modId()), settings, side);
        if (changed && side == Side.RULES) {
            events.rulesChanged(settings);
        }
        return saved;
    }

    private void reload(ModSettings settings, ConfigPaths paths, Side side) {
        ConfigLoad.Reloaded result = load.reload(paths, settings, side);
        if (result.status() == ConfigLoad.Reload.BROKEN) {
            events.brokenFile(new BrokenFile(settings.modId(), paths.file(side)));
        } else if (result.status() != ConfigLoad.Reload.STILL_BROKEN && result.report().hasProblems()) {
            events.problemsFound(settings.modId(), result.report());
        }
        if (result.status() == ConfigLoad.Reload.CHANGED && side == Side.RULES) {
            events.rulesChanged(settings);
        }
    }

    private static final class Global {
        private static final ConfigRegistry REGISTRY =
            new ConfigRegistry(ConfigHome::fromLoader, Clock.systemDefaultZone(), ModTexts.fromLoader());
    }
}
