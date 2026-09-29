package oas.dreyka.oascore.client.sync;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.Option;
import oas.dreyka.oascore.api.option.Parsed;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.Setting;
import oas.dreyka.oascore.config.Slot;
import oas.dreyka.oascore.config.sync.payload.RuleValuesPayload;

public final class RemoteRules {
    private final ConfigRegistry registry;
    private final Executor listeners;
    private boolean connected;

    public RemoteRules(ConfigRegistry registry, Executor listeners) {
        this.registry = registry;
        this.listeners = listeners;
    }

    public void connect() {
        forgetServer(true);
    }

    public void disconnect() {
        forgetServer(false);
    }

    public void apply(RuleValuesPayload payload) {
        List<Slot<?>> changed = new ArrayList<>();
        synchronized (this) {
            if (!connected) {
                return;
            }
            registry.find(payload.modId()).ifPresent(settings -> payload.values().forEach((key, text) ->
                settings.find(key)
                    .filter(setting -> setting.side() == Side.RULES)
                    .ifPresent(setting -> useServerValue(setting, text, changed))));
        }
        changed.forEach(Slot::notifyListeners);
    }

    private void forgetServer(boolean connectedAfter) {
        List<Slot<?>> changed = new ArrayList<>();
        synchronized (this) {
            registry.registered().forEach(settings -> settings.settings(Side.RULES).forEach(setting -> {
                if (forgetServerValue(setting.slot())) {
                    changed.add(setting.slot());
                }
            }));
            connected = connectedAfter;
        }
        if (!changed.isEmpty()) {
            listeners.execute(() -> changed.forEach(Slot::notifyListeners));
        }
    }

    private static <T> void useServerValue(Setting<T> setting, String text, List<Slot<?>> changed) {
        Option<T> option = setting.option();
        Parsed<T> parsed = option.parse(text);
        if (!parsed.isAccepted()) {
            return;
        }
        T value = option.clamp(parsed.value());
        T before = setting.slot().current();
        setting.slot().setRemote(value);
        if (!before.equals(value)) {
            changed.add(setting.slot());
        }
    }

    private static <T> boolean forgetServerValue(Slot<T> slot) {
        T before = slot.current();
        slot.clearRemote();
        return !before.equals(slot.current());
    }
}
