package oas.dreyka.oascore.config;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.Option;

/** The settings of one mod. Nothing can be added once they are registered. */
public final class ModSettings {
    /** Game masters, the players allowed to use /gamerule. */
    public static final int DEFAULT_RULES_LEVEL = 2;
    private static final int OWNER_LEVEL = 4;

    private final String modId;
    private final List<Setting<?>> settings = new CopyOnWriteArrayList<>();
    private int rulesLevel = DEFAULT_RULES_LEVEL;
    private boolean sealed;

    public ModSettings(String modId) {
        this.modId = modId;
    }

    public String modId() {
        return modId;
    }

    public synchronized <T> void add(String category, Side side, Option<T> option, Slot<T> slot) {
        if (sealed) {
            throw new IllegalStateException(
                modId + " declares " + option.key() + " after register: declare every setting before register");
        }
        if (find(option.key()).isPresent()) {
            throw new IllegalArgumentException(modId + " declares the option " + option.key() + " twice");
        }
        if (settings.stream().anyMatch(setting -> setting.category().equals(category) && setting.side() != side)) {
            throw new IllegalArgumentException(modId + " puts settings of two different sides in the category " + category);
        }
        slot.describe(modId, option.key());
        settings.add(new Setting<>(category, side, option, slot));
    }

    /** Operator level needed to change the rules of this mod, never under the default one. */
    public synchronized void rulesLevel(int level) {
        if (sealed) {
            throw new IllegalStateException(modId + " sets its rules level after register: set it before register");
        }
        if (level < DEFAULT_RULES_LEVEL || level > OWNER_LEVEL) {
            throw new IllegalArgumentException(
                modId + " asks for rules level " + level + ", it goes from " + DEFAULT_RULES_LEVEL + " to " + OWNER_LEVEL);
        }
        rulesLevel = level;
    }

    public synchronized int rulesLevel() {
        return rulesLevel;
    }

    public synchronized void seal() {
        sealed = true;
    }

    public List<Setting<?>> settings() {
        return List.copyOf(settings);
    }

    public List<Setting<?>> settings(Side side) {
        return settings.stream().filter(setting -> setting.side() == side).toList();
    }

    public List<String> categories(Side side) {
        return settings(side).stream().map(Setting::category).distinct().toList();
    }

    public boolean hasComputerSettings() {
        return hasSide(Side.DISPLAY) || hasSide(Side.LOCAL);
    }

    public boolean hasSide(Side side) {
        return settings.stream().anyMatch(setting -> setting.side() == side);
    }

    public Optional<Setting<?>> find(String key) {
        return settings.stream().filter(setting -> setting.key().equals(key)).findFirst();
    }

    public Map<String, String> formerKeys(Side side) {
        Map<String, String> formerKeys = new LinkedHashMap<>();
        settings(side).forEach(setting ->
            setting.option().formerKeys().forEach(former -> formerKeys.put(former, setting.key())));
        return formerKeys;
    }

    public void checkFormerKeys() {
        Set<String> seen = new HashSet<>();
        for (Setting<?> setting : settings) {
            for (String former : setting.option().formerKeys()) {
                if (find(former).isPresent() || !seen.add(former)) {
                    throw new IllegalStateException(modId + " uses " + former + " twice, as a former key or a current one");
                }
            }
        }
    }
}
