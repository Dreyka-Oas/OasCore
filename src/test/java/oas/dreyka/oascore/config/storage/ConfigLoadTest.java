package oas.dreyka.oascore.config.storage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.stream.Stream;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.fixture.settings.DemoSettings;
import oas.dreyka.oascore.config.fixture.TestClock;
import oas.dreyka.oascore.config.fixture.TestTexts;
import oas.dreyka.oascore.config.io.LoadReport;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/** Checks how unusual files are loaded and what is kept of them. */
class ConfigLoadTest {
    private static final Clock CLOCK = TestClock.FIXED;

    @TempDir
    Path oasRoot;

    private ConfigRegistry registry;
    private DemoSettings demo;

    @BeforeEach
    void defineDemo() throws IOException {
        registry = new ConfigRegistry(oasRoot, true, CLOCK, TestTexts.NONE);
        demo = new DemoSettings(registry.define("demo"));
        Files.createDirectories(rulesFile().getParent());
    }

    @AfterEach
    void closeRegistry() throws IOException {
        registry.close();
    }

    @Test
    void aFileAboveOneMebibyteGoesToTheBackupsUnread() throws IOException {
        String giant = "{\"general\": {\"sleepDistance\": 100, \"pad\": \"" + "x".repeat(2 << 20) + "\"}}";
        Files.writeString(rulesFile(), giant);
        registry.register("demo");
        assertEquals(48, demo.sleepDistance.get());
        assertEquals(new LoadReport.Problem(LoadReport.Kind.UNREADABLE, "", "it is larger than 1 MiB"),
            registry.lastRulesReport("demo").orElseThrow().problems().get(0));
        assertEquals(giant, Files.readString(backups().resolve(TestClock.FIRST_BACKUP)));
        assertTrue(Files.readString(rulesFile()).contains("\"sleepDistance\": 48"));
    }

    @Test
    void thousandsOfUnknownKeysGiveAFewLinesAndACount() throws IOException {
        StringBuilder json = new StringBuilder("{\"general\": {\"enabled\": false");
        for (int unknown = 0; unknown < 5000; unknown++) {
            json.append(", \"extra").append(unknown).append("\": 1");
        }
        Files.writeString(rulesFile(), json.append("}}").toString());
        try (LogLines log = new LogLines()) {
            registry.register("demo");
            List<String> lines = log.startingWith("demo.json: ");
            assertEquals(ProblemLog.LISTED + 1, lines.size());
            assertEquals("demo.json: " + (5000 - ProblemLog.LISTED) + " more problems are not listed", lines.get(lines.size() - 1));
        }
        assertEquals(false, demo.enabled.get());
    }

    @Test
    void whatARewriteLeavesOutIsCopiedFirstAndOnlyOnce() throws IOException {
        String newer = "{\"general\":{\"enabled\":false},\"optionFromNewerVersion\":9}";
        Files.writeString(rulesFile(), newer);
        registry.register("demo");
        registry.useExecutor(Side.RULES, reload -> { });
        assertFalse(Files.readString(rulesFile()).contains("optionFromNewerVersion"));
        assertEquals(newer, Files.readString(backups().resolve(TestClock.FIRST_BACKUP)));
        Files.writeString(rulesFile(), newer);
        try (ConfigRegistry nextStart = new ConfigRegistry(oasRoot, true, CLOCK, TestTexts.NONE)) {
            new DemoSettings(nextStart.define("demo"));
            nextStart.register("demo");
        }
        try (Stream<Path> kept = Files.list(backups())) {
            assertEquals(1, kept.count());
        }
    }

    @Test
    void aServerExplainsOnlyTheFileItLoads() throws IOException {
        Path serverRoot = oasRoot.resolve("server");
        try (ConfigRegistry server = new ConfigRegistry(serverRoot, false, CLOCK, TestTexts.NONE)) {
            new DemoSettings(server.define("demo"));
            server.register("demo");
        }
        String explanation = Files.readString(serverRoot.resolve("demo/demo.md"));
        assertTrue(explanation.contains("## general, in demo.json"), explanation);
        assertFalse(explanation.contains("demo-client.json"), explanation);
    }

    @Test
    void anExplanationThatDidNotChangeIsLeftAsItIs() throws IOException {
        registry.register("demo");
        Path explanation = oasRoot.resolve("demo/demo.md");
        FileTime before = FileTime.from(Instant.parse("2020-01-01T00:00:00Z"));
        Files.setLastModifiedTime(explanation, before);
        try (ConfigRegistry nextStart = new ConfigRegistry(oasRoot, true, CLOCK, TestTexts.NONE)) {
            new DemoSettings(nextStart.define("demo"));
            nextStart.register("demo");
        }
        assertEquals(before, Files.getLastModifiedTime(explanation));
    }

    @Test
    void aUtf16FileKeepsItsValuesAndIsSavedAsUtf8() throws IOException {
        Files.write(rulesFile(), "﻿{\"general\": {\"sleepDistance\": 100}}".getBytes(StandardCharsets.UTF_16LE));
        registry.register("demo");
        assertEquals(100, demo.sleepDistance.get());
        assertTrue(Files.readString(rulesFile()).contains("\"sleepDistance\": 100"));
        assertFalse(Files.exists(backups()));
    }

    @Test
    void aFolderInPlaceOfTheFileIsLeftAloneWithTheDefaults() throws IOException {
        Files.createDirectory(rulesFile());
        registry.register("demo");
        registry.edit("demo", "sleepDistance", "64", Side.RULES);
        assertEquals(64, demo.sleepDistance.get());
        assertTrue(Files.isDirectory(rulesFile()));
        assertFalse(Files.exists(backups()));
        assertEquals(List.of(LoadReport.Kind.FOLDER_IN_PLACE),
            registry.lastRulesReport("demo").orElseThrow().problems().stream().map(LoadReport.Problem::kind).toList());
    }

    private Path rulesFile() {
        return oasRoot.resolve("demo/demo.json");
    }

    private Path backups() {
        return oasRoot.resolve("demo/backup");
    }
}
