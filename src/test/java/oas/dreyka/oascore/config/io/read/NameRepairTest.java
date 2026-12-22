package oas.dreyka.oascore.config.io.read;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Set;
import oas.dreyka.oascore.config.io.LoadReport;
import org.junit.jupiter.api.Test;

/** Checks when a misspelt name is repaired. */
class NameRepairTest {
    @Test
    void oneTypoBetweenTwoOptionsIsLeftOut() {
        NameRepair.Result result = NameRepair.resolve(List.of("rangeB"), Set.of("rangeA", "rangeC"), Set.of(), Map.of());
        assertEquals(Map.of(), result.repaired());
        assertEquals(LoadReport.Kind.AMBIGUOUS_KEY, result.problems().get(0).kind());
    }

    @Test
    void anOptionAlreadyWrittenIsNeverATarget() {
        NameRepair.Result result = NameRepair.resolve(List.of("enabld"), Set.of("enabled", "nameTag"), Set.of("enabled"), Map.of());
        assertEquals(Map.of(), result.repaired());
        assertEquals(new LoadReport.Problem(LoadReport.Kind.UNKNOWN_KEY, "enabld", "enabled"), result.problems().get(0));
    }

    @Test
    void caseAloneIsRepaired() {
        NameRepair.Result result = NameRepair.resolve(List.of("SleepDistance"), Set.of("sleepDistance"), Set.of(), Map.of());
        assertEquals(Map.of("SleepDistance", "sleepDistance"), result.repaired());
    }
}
