package oas.dreyka.oascore.config.sync;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Clock;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicLong;
import oas.dreyka.oascore.api.option.Refusal;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.EditOutcome;
import oas.dreyka.oascore.config.fixture.settings.DemoSettings;
import oas.dreyka.oascore.config.fixture.GameBoot;
import oas.dreyka.oascore.config.fixture.TestTexts;
import oas.dreyka.oascore.config.sync.payload.EditRulePayload;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks that a player sending too many edits is slowed down alone. */
class EditFloodTest {
    private static final UUID ALEX = new UUID(0, 1);
    private static final UUID STEVE = new UUID(0, 2);

    @TempDir
    Path folder;

    private final AtomicLong now = new AtomicLong(5_000);
    private final EditRate rate = new EditRate(now::get);
    private ConfigRegistry registry;

    @BeforeAll
    static void bootstrap() {
        GameBoot.start();
    }

    @BeforeEach
    void registerDemo() {
        registry = new ConfigRegistry(folder, true, Clock.systemUTC(), TestTexts.NONE);
        new DemoSettings(registry.define("demo"));
        registry.register("demo");
    }

    @AfterEach
    void closeRegistry() throws IOException {
        registry.close();
    }

    @Test
    void aBurstPastTheLimitIsRefusedWhileAnotherPlayerStillEdits() {
        for (int edit = 0; edit < EditRate.MOST_EDITS; edit++) {
            assertTrue(rate.allows(ALEX), "edit " + edit + " of the burst");
        }

        assertFalse(rate.allows(ALEX));
        assertFalse(rate.allows(ALEX));
        assertTrue(rate.allows(STEVE));
    }

    @Test
    void anEditAfterTheWindowPassesAgain() {
        for (int edit = 0; edit <= EditRate.MOST_EDITS; edit++) {
            rate.allows(ALEX);
        }
        now.addAndGet(EditRate.WINDOW_MILLIS - 1);
        assertFalse(rate.allows(ALEX));

        now.incrementAndGet();
        assertTrue(rate.allows(ALEX));
    }

    @Test
    void aFloodIsAnsweredOncePerWindow() {
        int answers = 0;
        for (int edit = 0; edit < 30_000; edit++) {
            if (!rate.allows(ALEX) && rate.answersRefusal(ALEX)) {
                answers++;
            }
            if (edit % 10 == 9) {
                now.incrementAndGet();
            }
        }

        assertEquals(3, answers);
    }

    @Test
    void aRefusalOfOnePlayerLeavesTheOtherItsAnswer() {
        for (int edit = 0; edit < EditRate.MOST_EDITS; edit++) {
            rate.allows(ALEX);
            rate.allows(STEVE);
        }

        assertFalse(rate.allows(ALEX));
        assertTrue(rate.answersRefusal(ALEX));
        assertFalse(rate.answersRefusal(ALEX));
        assertFalse(rate.allows(STEVE));
        assertTrue(rate.answersRefusal(STEVE));
    }

    @Test
    void anOperatorClickingAsFastAsAHandCanIsNeverRefused() {
        for (int click = 0; click < 600; click++) {
            assertTrue(rate.allows(ALEX), "click " + click);
            now.addAndGet(1_000 / 15);
        }
    }

    @Test
    void aRefusedEditKeepsTheValueAndSaysWhyOnTheScreen() {
        EditRulePayload edit = new EditRulePayload("demo", "sleepDistance", "100");

        EditOutcome outcome = RuleEdits.refusedTooFast(edit, registry).outcome();

        assertEquals(EditOutcome.refused("48", Refusal.of(Refusal.Reason.TOO_FAST)), outcome);
        assertEquals("oascore.refusal.too_fast", outcome.refusal().orElseThrow().translationKey());
    }

    @Test
    void leftOutReportsStayBoundedAfterManyDistinctMods() {
        ReportedOnce reported = new ReportedOnce();
        for (int mod = 0; mod < 10_000; mod++) {
            assertTrue(reported.firstTime("mod" + mod + "#" + mod));
        }

        assertEquals(ReportedOnce.MOST_KEPT, reported.size());
        assertFalse(reported.firstTime("mod9999#9999"));
    }
}
