package oas.dreyka.oascore.client.screen.model;

import java.util.List;
import net.minecraft.client.Minecraft;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.client.platform.ClientNetwork;
import oas.dreyka.oascore.client.sync.ClientSync;
import oas.dreyka.oascore.client.sync.LocalEditor;
import oas.dreyka.oascore.client.sync.SettingEditor;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.ModTexts;
import oas.dreyka.oascore.config.sync.SchemaBuilder;
import oas.dreyka.oascore.config.sync.payload.schema.ModSchema;
import oas.dreyka.oascore.config.sync.payload.OpenScreenRequestPayload;

/** Builds the model of the screen from the local files, or from the server the player is on. */
public final class ModelSource {
    private static final List<Side> COMPUTER_SIDES = List.of(Side.DISPLAY, Side.LOCAL);

    private ModelSource() {
    }

    public static ScreenModel open(Minecraft client, ConfigRegistry registry) {
        ModTexts texts = ModTexts.fromLoader();
        String language = client.options.languageCode;
        List<ModSchema> display = schemas(registry, COMPUTER_SIDES, texts, language);
        SettingEditor displayEditor = new LocalEditor(registry, COMPUTER_SIDES);
        if (client.getConnection() == null) {
            List<ModSchema> rules = schemas(registry, Side.RULES, texts, language);
            return ScreenModel.local(rules, display, new LocalEditor(registry, Side.RULES), displayEditor);
        }
        if (!ClientNetwork.canSend(OpenScreenRequestPayload.KIND)) {
            return ScreenModel.withoutOasCore(display, displayEditor);
        }
        ClientNetwork.send(OpenScreenRequestPayload.INSTANCE);
        return ScreenModel.awaitingServer(display, ClientSync.editor(), displayEditor);
    }

    public static List<ModSchema> schemas(ConfigRegistry registry, Side side, ModTexts texts, String language) {
        return schemas(registry, List.of(side), texts, language);
    }

    public static List<ModSchema> schemas(ConfigRegistry registry, List<Side> sides, ModTexts texts, String language) {
        return registry.registered().stream()
            .filter(settings -> sides.stream().anyMatch(settings::hasSide))
            .map(settings -> SchemaBuilder.build(settings, sides, texts, language))
            .toList();
    }
}
