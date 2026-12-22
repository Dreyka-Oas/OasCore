package oas.dreyka.oascore.config.io;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Checks what counts as a fault in a settings file. */
class LoadReportTest {
    private static final LoadReport.Problem MOVED = new LoadReport.Problem(LoadReport.Kind.LEGACY_MOVED, "demo.json", "demo/demo.json");
    private static final LoadReport.Problem WRONG = new LoadReport.Problem(LoadReport.Kind.WRONG_TYPE, "general.size", "a number");

    @Test
    void anOldFilePutInItsNewPlaceIsNoFault() {
        assertEquals(0, new LoadReport(Path.of("demo.json"), List.of(MOVED)).faults());
        assertEquals(1, new LoadReport(Path.of("demo.json"), List.of(MOVED, WRONG)).faults());
    }
}
