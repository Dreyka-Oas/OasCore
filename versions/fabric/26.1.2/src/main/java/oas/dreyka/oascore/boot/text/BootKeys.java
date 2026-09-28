package oas.dreyka.oascore.boot.text;

import java.util.List;
import oas.dreyka.oascore.boot.report.InstallProblem;

public final class BootKeys {
    public static final String TITLE = "oascore.boot.title";
    public static final String INTRO = "oascore.boot.intro";
    public static final String ROW = "oascore.boot.row";
    public static final String VERSIONS = "oascore.boot.versions";
    public static final String VERSIONS_MISSING = "oascore.boot.versions.missing";
    public static final String VERSIONS_INSTALLED = "oascore.boot.versions.installed";
    public static final String NEEDED_BY = "oascore.boot.needed_by";
    public static final String VIOLATION = "oascore.boot.violation";
    public static final String DOWNLOAD = "oascore.boot.download";
    public static final String DOWNLOAD_NARRATION = "oascore.boot.download.narration";
    public static final String QUIT = "oascore.boot.quit";
    public static final String LOG_HEADER = "oascore.boot.log.header";
    public static final String LOG_LINK = "oascore.boot.log.link";
    public static final String LOG_FOOTER = "oascore.boot.log.footer";
    public static final String LOG_FOOTER_CLIENT = "oascore.boot.log.footer.client";
    public static final String KIND_MISSING = "oascore.boot.kind.missing";
    public static final String KIND_TOO_OLD = "oascore.boot.kind.too_old";
    public static final String KIND_DOES_NOT_FIT = "oascore.boot.kind.does_not_fit";
    public static final List<String> ALL = List.of(TITLE, INTRO, ROW, VERSIONS, VERSIONS_MISSING, VERSIONS_INSTALLED,
        NEEDED_BY, VIOLATION, DOWNLOAD, DOWNLOAD_NARRATION, QUIT, LOG_HEADER, LOG_LINK, LOG_FOOTER, LOG_FOOTER_CLIENT, KIND_MISSING, KIND_TOO_OLD, KIND_DOES_NOT_FIT);

    private BootKeys() {
    }

    public static String kind(InstallProblem.Kind kind) {
        return switch (kind) {
            case MISSING -> KIND_MISSING;
            case TOO_OLD -> KIND_TOO_OLD;
            case DOES_NOT_FIT -> KIND_DOES_NOT_FIT;
        };
    }
}
