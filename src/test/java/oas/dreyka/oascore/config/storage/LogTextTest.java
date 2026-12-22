package oas.dreyka.oascore.config.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.util.List;
import java.util.Random;
import oas.dreyka.oascore.config.io.LoadReport;
import org.junit.jupiter.api.Test;

/** Checks that a text from a file cannot break a line of the log. */
class LogTextTest {
    @Test
    void controlCharactersAreWrittenAsCodes() {
        assertEquals("a\\u000d\\u000ab\\u001b[31m\\u007f\\u0085\\u2028", LogText.oneLine("a\r\nb\u001b[31m\u007f\u0085\u2028"));
    }

    @Test
    void ordinaryTextIsLeftAsItIs() {
        assertEquals("", LogText.oneLine(""));
        assertEquals("$1 C:\\new \u00e9t\u00e9 \uD834\uDD1E", LogText.oneLine("$1 C:\\new \u00e9t\u00e9 \uD834\uDD1E"));
    }

    @Test
    void noRandomTextKeepsAControlCharacter() {
        long seed = System.nanoTime();
        System.out.println("LogTextTest seed " + seed);
        Random random = new Random(seed);
        for (int round = 0; round < 500; round++) {
            String text = random.ints(random.nextInt(40), 0, 0x2100)
                .collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append).toString();
            assertTrue(LogText.oneLine(text).chars().noneMatch(Character::isISOControl), "seed " + seed);
        }
    }

    @Test
    void aProblemOfAFileStaysOnOneLine() {
        try (LogLines log = new LogLines()) {
            ProblemLog.warn(Path.of("demo.json"), List.of(new LoadReport.Problem(LoadReport.Kind.DUPLICATE_KEY, "a\nb", "")));

            assertEquals(List.of("demo.json: a\\u000ab is written more than once, the first one is kept"), log.lines());
        }
    }
}
