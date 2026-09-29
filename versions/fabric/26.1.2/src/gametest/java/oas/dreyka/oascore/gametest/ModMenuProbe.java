package oas.dreyka.oascore.gametest;

import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.screens.Screen;

public final class ModMenuProbe {
    private ModMenuProbe() {
    }

    public static Screen openDemoSettings() {
        ModMenuApi entry = FabricLoader.getInstance().getEntrypointContainers("modmenu", ModMenuApi.class).stream()
            .filter(container -> container.getProvider().getMetadata().getId().equals("oascore"))
            .findFirst()
            .orElseThrow()
            .getEntrypoint();
        return entry.getProvidedConfigScreenFactories().get(DemoOptions.MOD_ID).create(null);
    }
}
