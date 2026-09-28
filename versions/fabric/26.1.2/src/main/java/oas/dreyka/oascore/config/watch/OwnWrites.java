package oas.dreyka.oascore.config.watch;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class OwnWrites {
    private final Map<Path, String> hashes = new ConcurrentHashMap<>();

    public void remember(Path file, String content) {
        hashes.put(key(file), hash(content.getBytes(StandardCharsets.UTF_8)));
    }

    public void forget(Path file) {
        hashes.remove(key(file));
    }

    public boolean isOwn(Path file) {
        String expected = hashes.get(key(file));
        if (expected == null) {
            return false;
        }
        try {
            return expected.equals(hash(Files.readAllBytes(file)));
        } catch (IOException e) {
            return false;
        }
    }

    private static Path key(Path file) {
        return file.toAbsolutePath().normalize();
    }

    private static String hash(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("this Java has no SHA-256", e);
        }
    }
}
