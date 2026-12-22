package oas.dreyka.oascore.client.sync;

import com.google.gson.JsonPrimitive;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.Executor;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.Option;
import oas.dreyka.oascore.api.option.Option.Parsed;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.Setting;
import oas.dreyka.oascore.config.Slot;
import oas.dreyka.oascore.config.sync.payload.RuleValuesPayload;

/** Puts the rules of the server over the local ones until the connection ends. Never saved here. */
public final class RemoteRules {
    private final ConfigRegistry registry;
    private final Executor listeners;
    private Object connection;

    public RemoteRules(ConfigRegistry registry, Executor listeners) {
        this.registry = registry;
        this.listeners = listeners;
    }

    public void connect(Object connection) {
        List<Change<?>> changed = new ArrayList<>();
        synchronized (this) {
            forgetServer(changed);
            this.connection = connection;
        }
        announceLater(changed);
    }

    public void disconnect(Object connection) {
        List<Change<?>> changed = new ArrayList<>();
        synchronized (this) {
            if (this.connection != connection) {
                return;
            }
            forgetServer(changed);
            this.connection = null;
        }
        announceLater(changed);
    }

    public void apply(Object connection, RuleValuesPayload payload) {
        List<Change<?>> changed = new ArrayList<>();
        synchronized (this) {
            if (this.connection == null || this.connection != connection) {
                return;
            }
            registry.find(payload.modId()).ifPresent(settings -> payload.values().forEach((key, text) ->
                settings.find(key)
                    .filter(setting -> setting.side() == Side.RULES)
                    .ifPresent(setting -> useServerValue(setting, text, changed))));
        }
        changed.forEach(Change::announce);
    }

    private void forgetServer(List<Change<?>> changed) {
        registry.registered().forEach(settings -> settings.settings(Side.RULES)
            .forEach(setting -> forgetServerValue(setting.slot(), changed)));
    }

    private void announceLater(List<Change<?>> changed) {
        if (!changed.isEmpty()) {
            listeners.execute(() -> changed.forEach(Change::announce));
        }
    }

    private static <T> void useServerValue(Setting<T> setting, String text, List<Change<?>> changed) {
        Option<T> option = setting.option();
        Optional<T> read = read(option, text);
        if (read.isEmpty()) {
            return;
        }
        T value = option.clamp(read.get());
        T before = setting.slot().current();
        setting.slot().setRemote(value);
        if (!before.equals(value)) {
            changed.add(new Change<>(setting.slot(), value));
        }
    }

    private static <T> Optional<T> read(Option<T> option, String text) {
        Parsed<T> parsed = option.parse(text);
        if (parsed.isAccepted()) {
            return Optional.of(parsed.value());
        }
        try {
            return option.fromJson(new JsonPrimitive(new BigDecimal(text.strip())));
        } catch (NumberFormatException e) {
            return Optional.empty();
        }
    }

    private static <T> void forgetServerValue(Slot<T> slot, List<Change<?>> changed) {
        T before = slot.current();
        slot.clearRemote();
        T after = slot.current();
        if (!before.equals(after)) {
            changed.add(new Change<>(slot, after));
        }
    }

    private record Change<T>(Slot<T> slot, T value) {
        void announce() {
            if (slot.current().equals(value)) {
                slot.notifyListeners();
            }
        }
    }
}
