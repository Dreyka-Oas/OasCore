package oas.dreyka.oascore.config.io;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

/** What was wrong in a settings file and what was done about it. */
public record LoadReport(Path file, List<Problem> problems) {
    private static final Set<Kind> COPIED_BEFORE_SAVE = Set.of(Kind.UNKNOWN_KEY, Kind.AMBIGUOUS_KEY, Kind.WRONG_TYPE,
        Kind.READ_AS_WINDOWS_1252, Kind.DUPLICATE_KEY, Kind.DROPPED_LIST_ENTRY);

    public LoadReport {
        problems = List.copyOf(problems);
    }

    public boolean hasProblems() {
        return !problems.isEmpty();
    }

    /** What the operators are told about: an old file put in its new place is no fault, only a line of the log. */
    public long faults() {
        return problems.stream().filter(problem -> problem.kind() != Kind.LEGACY_MOVED).count();
    }

    public boolean needsCopyBeforeSave() {
        return problems.stream().anyMatch(problem -> COPIED_BEFORE_SAVE.contains(problem.kind()));
    }

    public enum Kind {
        UNKNOWN_KEY,
        AMBIGUOUS_KEY,
        REPAIRED_KEY,
        WRONG_TYPE,
        OUT_OF_BOUNDS,
        UNREADABLE,
        MOVED_TO_BACKUP,
        LEGACY_MOVED,
        READ_AS_WINDOWS_1252,
        READ_AS_UTF_16,
        FOLDER_IN_PLACE,
        DUPLICATE_KEY,
        LOOSE_LIST_ENTRY,
        DROPPED_LIST_ENTRY
    }

    public record Problem(Kind kind, String key, String detail) {
        private static final String LEFT_OUT = ", left out";

        public String describe() {
            return switch (kind) {
                case UNKNOWN_KEY -> "unknown option " + key + LEFT_OUT
                    + (detail.isEmpty() ? "" : ", closest option: " + detail);
                case AMBIGUOUS_KEY -> key + " could be " + detail + LEFT_OUT;
                case REPAIRED_KEY -> key + " read as " + detail;
                case WRONG_TYPE -> key + " should be " + detail + ", left as it was";
                case OUT_OF_BOUNDS -> key + " was out of bounds, set to " + detail;
                case UNREADABLE -> "the file cannot be read: " + detail;
                case MOVED_TO_BACKUP -> "the file was moved to backup/" + detail + " and the defaults written";
                case LEGACY_MOVED -> "the old file " + key + " was moved to " + detail;
                case READ_AS_WINDOWS_1252 -> "the file was not UTF-8, it was read as Windows-1252 and is saved as UTF-8";
                case READ_AS_UTF_16 -> "the file was UTF-16, it is saved as UTF-8";
                case FOLDER_IN_PLACE -> "a folder sits where the file should be, OasCore leaves it alone and uses the defaults";
                case DUPLICATE_KEY -> key + " is written more than once, the first one is kept";
                case LOOSE_LIST_ENTRY -> key + " holds " + detail + " without double quotes, read as written";
                case DROPPED_LIST_ENTRY -> key + " had entries of the wrong form or written twice, kept " + detail;
            };
        }
    }
}
