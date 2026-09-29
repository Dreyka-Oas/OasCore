package oas.dreyka.oascore.client.sync;

import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.Option;
import oas.dreyka.oascore.api.option.Parsed;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.Setting;
import oas.dreyka.oascore.config.sync.payload.RuleValuesPayload;

public final class RemoteRules {
    private RemoteRules() {
    }

    public static void apply(ConfigRegistry registry, RuleValuesPayload payload) {
        registry.find(payload.modId()).ifPresent(settings -> payload.values().forEach((key, text) ->
            settings.find(key)
                .filter(setting -> setting.side() == Side.RULES)
                .ifPresent(setting -> useServerValue(setting, text))));
    }

    public static void clear(ConfigRegistry registry) {
        registry.registered().forEach(settings ->
            settings.settings(Side.RULES).forEach(setting -> forgetServerValue(setting)));
    }

    private static <T> void useServerValue(Setting<T> setting, String text) {
        Option<T> option = setting.option();
        Parsed<T> parsed = option.parse(text);
        if (!parsed.isAccepted()) {
            return;
        }
        T value = option.clamp(parsed.value());
        T before = setting.slot().current();
        setting.slot().setRemote(value);
        if (!before.equals(value)) {
            setting.slot().notifyListeners();
        }
    }

    private static <T> void forgetServerValue(Setting<T> setting) {
        T before = setting.slot().current();
        setting.slot().clearRemote();
        if (!before.equals(setting.slot().current())) {
            setting.slot().notifyListeners();
        }
    }
}
