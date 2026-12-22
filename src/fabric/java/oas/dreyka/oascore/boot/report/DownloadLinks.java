package oas.dreyka.oascore.boot.report;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Where to download a missing mod: a known link, its homepage, or a search on Modrinth. */
public final class DownloadLinks {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");
    private static final String TABLE = "/oascore/links.json";
    private static final String SEARCH = "https://modrinth.com/mods?q=";

    private final Map<String, KnownTarget> table;

    public DownloadLinks(Map<String, KnownTarget> table) {
        Map<String, KnownTarget> known = new HashMap<>(table);
        known.values().removeIf(Objects::isNull);
        this.table = Map.copyOf(known);
    }

    public static DownloadLinks bundled() {
        return read(TABLE, LOGGER);
    }

    static DownloadLinks read(String resource, Logger logger) {
        try (InputStream in = DownloadLinks.class.getResourceAsStream(resource)) {
            return in == null ? unreadable(resource, logger) : parse(resource, new InputStreamReader(in, StandardCharsets.UTF_8), logger);
        } catch (IOException e) {
            return unreadable(resource, logger);
        }
    }

    static DownloadLinks parse(String resource, Reader reader, Logger logger) {
        try {
            JsonElement root = JsonParser.parseReader(reader);
            if (!root.isJsonObject()) {
                return unreadable(resource, logger);
            }
            Map<String, KnownTarget> table = new HashMap<>();
            root.getAsJsonObject().entrySet().forEach(entry -> known(entry.getValue()).ifPresentOrElse(
                target -> table.put(entry.getKey(), target),
                () -> logger.warn("OasCore skips the download link {} in {}, it needs a name and a link", entry.getKey(), resource)));
            return new DownloadLinks(table);
        } catch (JsonParseException e) {
            return unreadable(resource, logger);
        }
    }

    private static Optional<KnownTarget> known(JsonElement entry) {
        if (!entry.isJsonObject()) {
            return Optional.empty();
        }
        JsonObject fields = entry.getAsJsonObject();
        return text(fields, "name").flatMap(name -> text(fields, "link").map(link -> new KnownTarget(name, link)));
    }

    private static Optional<String> text(JsonObject fields, String field) {
        JsonElement value = fields.get(field);
        boolean isText = value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString();
        return isText ? Optional.of(value.getAsString()) : Optional.empty();
    }

    private static DownloadLinks unreadable(String resource, Logger logger) {
        logger.warn("OasCore cannot read its download links in {}, the report points to homepages and Modrinth searches", resource);
        return new DownloadLinks(Map.of());
    }

    public Optional<String> knownName(String targetId) {
        return Optional.ofNullable(table.get(targetId)).map(KnownTarget::name);
    }

    public String linkFor(String targetId, Optional<String> homepage) {
        KnownTarget known = table.get(targetId);
        if (known != null) {
            return known.link();
        }
        return homepage.filter(url -> url.startsWith("https://") || url.startsWith("http://"))
            .orElse(SEARCH + URLEncoder.encode(targetId, StandardCharsets.UTF_8));
    }

    public record KnownTarget(String name, String link) {
    }
}
