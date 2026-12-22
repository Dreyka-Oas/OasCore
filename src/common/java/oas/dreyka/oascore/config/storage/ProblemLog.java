package oas.dreyka.oascore.config.storage;

import java.nio.file.Path;
import java.util.List;
import oas.dreyka.oascore.config.io.LoadReport;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Logs the first problems of a file, then only how many are left. */
final class ProblemLog {
    static final int LISTED = 20;
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");

    private ProblemLog() {
    }

    static void warn(Path file, List<LoadReport.Problem> problems) {
        problems.stream().limit(LISTED).forEach(problem -> LOGGER.warn("{}: {}", file.getFileName(), LogText.oneLine(problem.describe())));
        if (problems.size() > LISTED) {
            LOGGER.warn("{}: {} more problems are not listed", file.getFileName(), problems.size() - LISTED);
        }
    }
}
