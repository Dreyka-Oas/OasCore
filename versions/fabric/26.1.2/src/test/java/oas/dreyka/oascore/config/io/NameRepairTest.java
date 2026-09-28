package oas.dreyka.oascore.config.io;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;
import java.util.Set;
import org.junit.jupiter.api.Test;

class NameRepairTest {
    @Test
    void oneTypoBetweenTwoOptionsIsLeftOut() {
        NameRepair.Result result = NameRepair.resolve(List.of("rangeB"), Set.of("rangeA", "rangeC"), Set.of(), Map.of());
        assertEquals(Map.of(), result.repaired());
        assertEquals(LoadReport.Kind.AMBIGUOUS_KEY, result.problems().getFirst().kind());
    }

    @Test
    void anOptionAlreadyWrittenIsNeverATarget() {
        NameRepair.Result result = NameRepair.resolve(List.of("enabld"), Set.of("enabled", "nameTag"), Set.of("enabled"), Map.of());
        assertEquals(Map.of(), result.repaired());
        assertEquals(new LoadReport.Problem(LoadReport.Kind.UNKNOWN_KEY, "enabld", "enabled"), result.problems().getFirst());
    }

    @Test
    void caseAloneIsRepaired() {
        NameRepair.Result result = NameRepair.resolve(List.of("SleepDistance"), Set.of("sleepDistance"), Set.of(), Map.of());
        assertEquals(Map.of("SleepDistance", "sleepDistance"), result.repaired());
    }
}
