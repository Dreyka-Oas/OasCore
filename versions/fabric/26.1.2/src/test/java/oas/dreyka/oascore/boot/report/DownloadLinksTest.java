package oas.dreyka.oascore.boot.report;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class DownloadLinksTest {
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
}
