package oas.dreyka.oascore.boot.text;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import net.fabricmc.loader.api.Version;
import oas.dreyka.oascore.boot.report.InstallProblem;

public final class ProblemText {
    private ProblemText() {
    }

    public static String kindKey(InstallProblem.Kind kind) {
        return BootKeys.kind(kind);
    }

    public static Optional<KeyedText> versions(InstallProblem problem) {
        Optional<String> installed = problem.installed().map(Version::getFriendlyString);
        Optional<String> minimum = problem.minimum().map(ProblemText::minimum);
        if (installed.isPresent() && minimum.isPresent()) {
            return Optional.of(new KeyedText(BootKeys.VERSIONS, List.of(installed.get(), minimum.get())));
        }
        if (minimum.isPresent()) {
            return Optional.of(new KeyedText(BootKeys.VERSIONS_MISSING, List.of(minimum.get())));
        }
        return installed.map(version -> new KeyedText(BootKeys.VERSIONS_INSTALLED, List.of(version)));
    }

    public static String requesters(InstallProblem problem) {
        return String.join(", ", problem.requesters());
    }

    private static String minimum(InstallProblem.Minimum minimum) {
        String version = minimum.version().getFriendlyString();
        return minimum.exclusive() ? "> " + version : version;
    }

    public record KeyedText(String key, List<String> args) {
        public KeyedText {
            args = List.copyOf(args);
        }

        public String format(BootText text) {
            return String.format(Locale.ROOT, text.template(key), args.toArray());
        }
    }
}
