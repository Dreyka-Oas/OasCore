package oas.dreyka.oascore.boot.report;

import java.util.Optional;
import net.fabricmc.loader.api.Version;

public record ModFacts(String id, String name, Version version, Optional<String> homepage) {
}
