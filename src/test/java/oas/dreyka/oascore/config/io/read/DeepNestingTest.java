package oas.dreyka.oascore.config.io.read;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import oas.dreyka.oascore.config.fixture.settings.DemoSettings;
import oas.dreyka.oascore.config.fixture.settings.FlagSettings;
import oas.dreyka.oascore.config.fixture.settings.ListSettings;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.io.read.ConfigFileReader.Status;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks that a file nested very deep never stops the game. */
class DeepNestingTest {
    private static final int VERY_DEEP = 100_000;

    @TempDir
    Path folder;

    private final ModSettings demo = DemoSettings.standalone().settings;

    @Test
    void aFileNestedVeryDeepIsBroken() throws IOException {
        assertEquals(Status.UNREADABLE, status(objects(VERY_DEEP)));
        assertEquals(Status.UNREADABLE, status("{\"a\":".repeat(VERY_DEEP)));
    }

    @Test
    void theDeepestFileAcceptedIsStillRead() throws IOException {
        assertEquals(Status.READ, status(objects(FirstKeyTree.DEEPEST)));
        assertEquals(Status.UNREADABLE, status(objects(FirstKeyTree.DEEPEST + 1)));
    }

    @Test
    void anyDepthIsEitherReadOrBroken() throws IOException {
        long seed = System.nanoTime();
        System.out.println("DeepNestingTest seed " + seed);
        Random random = new Random(seed);
        for (int round = 0; round < 300; round++) {
            int depth = 1 + random.nextInt(random.nextBoolean() ? 2 * FirstKeyTree.DEEPEST : 20_000);
            Status expected = depth <= FirstKeyTree.DEEPEST ? Status.READ : Status.UNREADABLE;
            assertEquals(expected, status(objects(depth)), "depth " + depth + ", seed " + seed);
        }
    }

    @Test
    void deepListsNeverStopTheGame() throws IOException {
        String lists = "[".repeat(VERY_DEEP) + "]".repeat(VERY_DEEP);
        status(lists);
        status("{\"general\":{\"sleepDistance\":" + lists + "}}");
        status("{\"limits\":{\"nameTag\":[" + objects(VERY_DEEP) + "]}}");
        for (String option : List.of("bannedWords", "blocks", "heights")) {
            ReadOutcomes.read(folder, ListSettings.standalone().settings, "{\"" + option + "\":[" + lists + "]}");
        }
        ReadOutcomes.read(folder, FlagSettings.standalone().settings, "{\"rules\":{\"everything\":" + lists + "}}");
    }

    private Status status(String json) throws IOException {
        return ReadOutcomes.read(folder, demo, json).status();
    }

    private static String objects(int depth) {
        return "{\"sleepDistance\":100,\"a\":".repeat(depth - 1) + "{\"sleepDistance\":100}" + "}".repeat(depth - 1);
    }
}
