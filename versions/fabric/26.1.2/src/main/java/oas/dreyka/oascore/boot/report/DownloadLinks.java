package oas.dreyka.oascore.boot.report;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Type;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class DownloadLinks {
    private static final Logger LOGGER = LoggerFactory.getLogger("OasCore");
    private static final String TABLE = "/oascore/links.json";
    private static final String SEARCH = "https://modrinth.com/mods?q=";
    private static final Type TABLE_TYPE = new TypeToken<Map<String, KnownTarget>>() { }.getType();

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
        Optional<Map<String, KnownTarget>> parsed = parse(resource);
        if (parsed.isEmpty()) {
            logger.warn("OasCore cannot read its download links in {}, the report points to homepages and Modrinth searches", resource);
        }
        return new DownloadLinks(parsed.orElse(Map.of()));
    }

    private static Optional<Map<String, KnownTarget>> parse(String resource) {
        try (InputStream in = DownloadLinks.class.getResourceAsStream(resource)) {
            if (in == null) {
                return Optional.empty();
            }
            return Optional.ofNullable(new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), TABLE_TYPE));
        } catch (IOException | JsonParseException e) {
            return Optional.empty();
        }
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
