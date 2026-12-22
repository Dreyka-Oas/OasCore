package oas.dreyka.oascore.config.io;

import java.nio.file.Path;
import oas.dreyka.oascore.api.Side;

/** Where the files of one mod are. */
public record ConfigPaths(String modId, Path directory) {
    public static final String JSON = ".json";

    public static ConfigPaths of(Path oasRoot, String modId) {
        return new ConfigPaths(modId, oasRoot.resolve(modId));
    }

    public static String fileName(String modId, Side side) {
        return switch (side) {
            case RULES -> modId + JSON;
            case DISPLAY -> modId + "-client.json";
            case LOCAL -> modId + "-local.json";
        };
    }

    public Path file(Side side) {
        return directory.resolve(fileName(modId, side));
    }

    public Path explanation() {
        return directory.resolve(modId + ".md");
    }

    public Path backups() {
        return directory.resolve("backup");
    }

    public Path legacy() {
        return directory.resolveSibling(modId + JSON);
    }
}
