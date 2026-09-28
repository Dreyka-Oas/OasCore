package oas.dreyka.oascore.config.io;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.Setting;

public final class ConfigFileWriter {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private ConfigFileWriter() {
    }

    public static String render(ModSettings settings, Side side) {
        JsonObject root = new JsonObject();
        for (String category : settings.categories(side)) {
            JsonObject group = new JsonObject();
            settings.settings(side).stream()
                .filter(setting -> setting.category().equals(category))
                .forEach(setting -> group.add(setting.key(), localJson(setting)));
            root.add(category, group);
        }
        return GSON.toJson(root) + "\n";
    }

    public static void write(Path file, String content) throws IOException {
        Files.createDirectories(file.getParent());
        Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
        Files.writeString(temporary, content);
        try {
            Files.move(temporary, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (AtomicMoveNotSupportedException e) {
            Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
        }
    }

    private static <T> JsonElement localJson(Setting<T> setting) {
        return setting.option().toJson(setting.slot().local());
    }
}
