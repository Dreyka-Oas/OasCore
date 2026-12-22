package oas.dreyka.oascore.boot;

import java.util.List;
import java.util.Optional;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.Version;
import net.fabricmc.loader.api.VersionParsingException;
import net.fabricmc.loader.api.metadata.ModMetadata;
import oas.dreyka.oascore.boot.report.CheckedMod;
import oas.dreyka.oascore.boot.report.DownloadLinks;
import oas.dreyka.oascore.boot.report.InstallReport;
import oas.dreyka.oascore.boot.report.ModFacts;
import oas.dreyka.oascore.boot.report.RequirementAggregator;
import oas.dreyka.oascore.boot.report.RequirementReader;

/** Checks once per launch that everything the mods need is there. */
public final class InstallCheck {
    private InstallCheck() {
    }

    public static InstallReport report() {
        return Holder.REPORT;
    }

    private static InstallReport compute(FabricLoader loader) {
        List<CheckedMod> mods = loader.getAllMods().stream().map(InstallCheck::checkedMod).toList();
        return new RequirementAggregator(DownloadLinks.bundled())
            .aggregate(RequirementReader.read(mods), targetId -> facts(loader, targetId));
    }

    private static CheckedMod checkedMod(ModContainer container) {
        ModMetadata metadata = container.getMetadata();
        List<CheckedMod.Dependency> dependencies = metadata.getDependencies().stream()
            .map(dependency -> new CheckedMod.Dependency(dependency.getKind(), dependency.getModId(),
                List.copyOf(dependency.getVersionRequirements())))
            .toList();
        return new CheckedMod(metadata.getId(), metadata.getName(), dependencies);
    }

    private static Optional<ModFacts> facts(FabricLoader loader, String targetId) {
        if (targetId.equals(RequirementAggregator.JAVA_ID)) {
            return Optional.of(javaFacts());
        }
        return loader.getModContainer(targetId).map(ModContainer::getMetadata)
            .map(metadata -> new ModFacts(metadata.getId(), metadata.getName(), metadata.getVersion(),
                metadata.getContact().get("homepage")));
    }

    private static ModFacts javaFacts() {
        try {
            Version running = Version.parse(String.valueOf(Runtime.version().feature()));
            return new ModFacts(RequirementAggregator.JAVA_ID, "Java", running, Optional.empty());
        } catch (VersionParsingException e) {
            throw new IllegalStateException("the running Java version cannot be read", e);
        }
    }

    private static final class Holder {
        private static final InstallReport REPORT = compute(FabricLoader.getInstance());
    }
}
