package oas.dreyka.oascore.config.watch;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/** Remembers what OasCore wrote, to tell it from a hand edit. */
public final class OwnWrites {
    private static final int FINGERPRINT_BYTES = 1 << 20;

    private final Map<Path, Written> written = new ConcurrentHashMap<>();

    public synchronized void write(Path file, String content, Write write) throws IOException {
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        Path key = key(file);
        Written former = written.put(key, new Written(bytes.length, hash(bytes)));
        try {
            write.run();
        } catch (IOException | RuntimeException e) {
            if (former == null) {
                written.remove(key);
            } else {
                written.put(key, former);
            }
            throw e;
        }
    }

    public synchronized boolean takeHandEdit(Path file) {
        if (isOwn(file)) {
            return false;
        }
        written.remove(key(file));
        return true;
    }

    private boolean isOwn(Path file) {
        Written expected = written.get(key(file));
        if (expected == null) {
            return false;
        }
        try {
            return Files.size(file) == expected.size() && expected.hash().equals(hash(Files.readAllBytes(file)));
        } catch (IOException e) {
            return false;
        }
    }

    public static String fingerprint(Path file) throws IOException {
        try (InputStream in = Files.newInputStream(file)) {
            return Files.size(file) + ":" + hash(in.readNBytes(FINGERPRINT_BYTES));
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

    @FunctionalInterface
    public interface Write {
        void run() throws IOException;
    }

    private record Written(long size, String hash) {
    }
}
