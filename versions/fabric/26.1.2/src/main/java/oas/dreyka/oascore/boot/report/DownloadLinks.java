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
import java.util.Map;
import java.util.Optional;

public final class DownloadLinks {
    private static final String TABLE = "/oascore/links.json";
    private static final String SEARCH = "https://modrinth.com/mods?q=";
    private static final Type TABLE_TYPE = new TypeToken<Map<String, KnownTarget>>() { }.getType();

    private final Map<String, KnownTarget> table;

    public DownloadLinks(Map<String, KnownTarget> table) {
        this.table = Map.copyOf(table);
    }

    public static DownloadLinks bundled() {
        try (InputStream in = DownloadLinks.class.getResourceAsStream(TABLE)) {
            if (in == null) {
                return new DownloadLinks(Map.of());
            }
            Map<String, KnownTarget> parsed = new Gson().fromJson(new InputStreamReader(in, StandardCharsets.UTF_8), TABLE_TYPE);
            return new DownloadLinks(parsed == null ? Map.of() : parsed);
        } catch (IOException | JsonParseException e) {
            return new DownloadLinks(Map.of());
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
