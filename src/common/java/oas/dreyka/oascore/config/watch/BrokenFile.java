package oas.dreyka.oascore.config.watch;

import java.nio.file.Path;

/** A settings file that could not be read. */
public record BrokenFile(String modId, Path file) {
}
