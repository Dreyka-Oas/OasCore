package oas.dreyka.oascore.config.watch;

import java.nio.file.Path;

public record BrokenFile(String modId, Path file) {
}
