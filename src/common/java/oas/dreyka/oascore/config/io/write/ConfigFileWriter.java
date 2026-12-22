package oas.dreyka.oascore.config.io.write;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.WritableByteChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystemLoopException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.UUID;
import java.util.function.Function;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.Setting;

/** Writes a file through a temporary one, so a crash never leaves half a file. */
public final class ConfigFileWriter {
    private static final int MAX_LINKS = 40;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static final FileReplace REPLACE = FileReplace.onDisk();

    private ConfigFileWriter() {
    }

    public static String render(ModSettings settings, Side side) {
        JsonObject root = new JsonObject();
        for (String category : settings.categories(side)) {
            JsonObject group = new JsonObject();
            settings.settings(side).stream()
                .filter(setting -> setting.category().equals(category))
                .forEach(setting -> group.add(setting.key(), localJson(setting)));
            root.add(category, group);
        }
        return GSON.toJson(root) + "\n";
    }

    public static void write(Path file, String content) throws IOException {
        write(file, content, channel -> channel);
    }

    public static boolean writeIfChanged(Path file, String content) throws IOException {
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        if (Files.isRegularFile(file) && Files.size(file) == bytes.length && Arrays.equals(Files.readAllBytes(file), bytes)) {
            return false;
        }
        write(file, content);
        return true;
    }

    static void write(Path file, String content, Function<FileChannel, WritableByteChannel> view) throws IOException {
        write(file, content, view, REPLACE);
    }

    static void write(Path file, String content, Function<FileChannel, WritableByteChannel> view, FileReplace replace)
            throws IOException {
        Files.createDirectories(file.getParent());
        Path destination = followLinks(file);
        Path temporary = destination.resolveSibling(destination.getFileName() + "." + UUID.randomUUID() + ".tmp");
        try {
            writeDurably(temporary, content, view);
            replace.replace(temporary, destination);
        } catch (IOException e) {
            Files.deleteIfExists(temporary);
            throw e;
        }
    }

    private static void writeDurably(Path temporary, String content, Function<FileChannel, WritableByteChannel> view)
            throws IOException {
        byte[] bytes = content.getBytes(StandardCharsets.UTF_8);
        try (FileChannel channel = FileChannel.open(temporary, StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
            WritableByteChannel target = view.apply(channel);
            ByteBuffer buffer = ByteBuffer.wrap(bytes);
            while (buffer.hasRemaining()) {
                target.write(buffer);
            }
            channel.force(true);
        }
    }

    private static Path followLinks(Path file) throws IOException {
        Path destination = file;
        for (int hops = 0; Files.isSymbolicLink(destination); hops++) {
            if (hops == MAX_LINKS) {
                throw new FileSystemLoopException(file.toString());
            }
            destination = destination.resolveSibling(Files.readSymbolicLink(destination));
        }
        return destination;
    }

    private static <T> JsonElement localJson(Setting<T> setting) {
        return setting.option().toJson(setting.slot().local());
    }
}
