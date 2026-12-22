package oas.dreyka.oascore.config.fixture;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

/** A clock that never moves, and the name of the first backup it gives. */
public final class TestClock {
    public static final Clock FIXED = Clock.fixed(Instant.parse("2026-09-28T10:00:00Z"), ZoneOffset.UTC);
    public static final String FIRST_BACKUP = "demo-20260928-100000-000.json";

    private TestClock() {
    }
}
