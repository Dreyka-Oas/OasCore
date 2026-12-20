package oas.dreyka.oascore.boot.report;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.StringReader;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.slf4j.event.EventRecordingLogger;
import org.slf4j.event.Level;
import org.slf4j.event.SubstituteLoggingEvent;
import org.slf4j.helpers.SubstituteLogger;

class DownloadLinksTest {
    private static final String TABLE = "/oascore/links.json";
    private final DownloadLinks links = new DownloadLinks(Map.of(
        "fabric-api", new DownloadLinks.KnownTarget("Fabric API", "https://modrinth.com/mod/fabric-api")));

    @Test
    void knownTableWinsOverTheHomepage() {
        assertEquals("https://modrinth.com/mod/fabric-api", links.linkFor("fabric-api", Optional.of("https://fabricmc.net")));
    }

    @Test
    void homepageComesSecond() {
        assertEquals("https://example.org/mod", links.linkFor("somemod", Optional.of("https://example.org/mod")));
    }

    @Test
    void modrinthSearchComesLast() {
        assertEquals("https://modrinth.com/mods?q=some+mod", links.linkFor("some mod", Optional.empty()));
    }

    @Test
    void bundledTableLeadsJavaToAdoptium() {
        assertEquals("https://adoptium.net/", DownloadLinks.bundled().linkFor("java", Optional.empty()));
        assertEquals(Optional.of("Fabric API"), DownloadLinks.bundled().knownName("fabric-api"));
    }

    @Test
    void aNullEntryIsSkippedAndTheOthersKept() {
        Map<String, DownloadLinks.KnownTarget> table = new HashMap<>();
        table.put("broken", null);
        table.put("fabric-api", new DownloadLinks.KnownTarget("Fabric API", "https://modrinth.com/mod/fabric-api"));
        DownloadLinks withNull = new DownloadLinks(table);
        assertEquals(Optional.of("Fabric API"), withNull.knownName("fabric-api"));
        assertEquals(Optional.empty(), withNull.knownName("broken"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"/oascore/missing.json", "/assets/oascore/icon.png"})
    void aTableThatCannotBeReadLogsOneWarningNamingIt(String resource) {
        Queue<SubstituteLoggingEvent> events = new ArrayDeque<>();
        DownloadLinks read = DownloadLinks.read(resource, new EventRecordingLogger(new SubstituteLogger("OasCore", events, false), events));
        assertEquals(1, events.size());
        assertEquals(Level.WARN, events.peek().getLevel());
        assertArrayEquals(new Object[] {resource}, events.peek().getArgumentArray());
        assertEquals("https://modrinth.com/mods?q=java", read.linkFor("java", Optional.empty()));
    }

    @Test
    void anEntryWithoutANameAndALinkIsSkippedWithOneWarningNamingIt() {
        Queue<SubstituteLoggingEvent> events = new ArrayDeque<>();
        DownloadLinks read = parse("{\"a\": {\"name\": \"A\"}, \"b\": {\"name\": \"B\", \"link\": \"https://b\"}}", events);
        assertEquals(Optional.empty(), read.knownName("a"));
        assertEquals("https://modrinth.com/mods?q=a", read.linkFor("a", Optional.empty()));
        assertEquals("https://b", read.linkFor("b", Optional.empty()));
        assertEquals(1, events.size());
        assertEquals(Level.WARN, events.peek().getLevel());
        assertArrayEquals(new Object[] {"a", TABLE}, events.peek().getArgumentArray());
    }

    @Test
    void aDuplicateKeyKeepsTheLastValueAndTheOtherEntries() {
        Queue<SubstituteLoggingEvent> events = new ArrayDeque<>();
        DownloadLinks read = parse("{\"a\": {\"name\": \"A\", \"link\": \"https://a1\"}, \"b\": {\"name\": \"B\", \"link\": \"https://b\"},"
            + " \"a\": {\"name\": \"A\", \"link\": \"https://a2\"}}", events);
        assertEquals("https://a2", read.linkFor("a", Optional.empty()));
        assertEquals("https://b", read.linkFor("b", Optional.empty()));
        assertEquals(0, events.size());
    }

    private static DownloadLinks parse(String json, Queue<SubstituteLoggingEvent> events) {
        return DownloadLinks.parse(TABLE, new StringReader(json), new EventRecordingLogger(new SubstituteLogger("OasCore", events, false), events));
    }
}
