package oas.dreyka.oascore.client.entry;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import java.util.LinkedHashMap;
import java.util.Map;
import oas.dreyka.oascore.client.screen.ConfigScreen;
import oas.dreyka.oascore.config.ConfigRegistry;

/** Opens the settings screen from Mod Menu. */
public final class ModMenuEntry implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> new ConfigScreen(parent, "");
    }

    @Override
    public Map<String, ConfigScreenFactory<?>> getProvidedConfigScreenFactories() {
        Map<String, ConfigScreenFactory<?>> factories = new LinkedHashMap<>();
        ConfigRegistry.global().registered().forEach(settings ->
            factories.put(settings.modId(), screenFor(settings.modId())));
        return factories;
    }

    private static ConfigScreenFactory<ConfigScreen> screenFor(String modId) {
        return parent -> new ConfigScreen(parent, modId);
    }
}
