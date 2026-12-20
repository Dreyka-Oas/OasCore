package oas.dreyka.oascore.config.io;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.WritableByteChannel;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.stream.Stream;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.TestOptions;
import oas.dreyka.oascore.api.option.list.IdKind;
import oas.dreyka.oascore.config.ModSettings;
import oas.dreyka.oascore.config.fixture.DemoSettings;
import oas.dreyka.oascore.config.fixture.FileSystemSupport;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ConfigFileWriterTest {
    @TempDir
    Path folder;

    @Test
    void rulesAreWrittenByCategoryInDeclarationOrder() {
        assertEquals("""
            {
              "general": {
                "enabled": true,
                "sleepDistance": 48,
                "wakeChance": 0.25,
                "sendMode": "grouped"
              },
              "limits": {
                "maxSleepers": 64,
                "nameTag": "Sleepy"
              }
            }
            """, ConfigFileWriter.render(DemoSettings.standalone().settings, Side.RULES));
    }

    @Test
    void aListIsWrittenAsAJsonArray() {
        ModSettings settings = new ModSettings("demo");
        TestOptions.wrap(settings).rules("general").idList("blocks", IdKind.BLOCK, List.of("stone", "create:gear"));
        assertEquals("""
            {
              "general": {
                "blocks": [
                  "minecraft:stone",
                  "create:gear"
                ]
              }
            }
            """, ConfigFileWriter.render(settings, Side.RULES));
    }

    @Test
    void displaySettingsGoToTheirOwnFile() {
        assertEquals("""
            {
              "display": {
                "showParticles": true
              }
            }
            """, ConfigFileWriter.render(DemoSettings.standalone().settings, Side.DISPLAY));
    }

    @Test
    void writingReplacesTheWholeFileAndLeavesNoTemporaryFile() throws IOException {
        Path file = folder.resolve("demo").resolve("demo.json");
        ConfigFileWriter.write(file, "{\"a\": 1}\n");
        ConfigFileWriter.write(file, "{}\n");
        assertEquals("{}\n", Files.readString(file));
        try (Stream<Path> files = Files.list(file.getParent())) {
            assertEquals(List.of(file), files.toList());
        }
    }

    @Test
    void aChannelThatWritesAFewBytesAtATimeStillWritesTheWholeFile() throws IOException {
        Path file = folder.resolve("demo.json");
        String content = "{\"nameTag\": \"" + "z".repeat(200) + "\"}\n";
        ConfigFileWriter.write(file, content, FewBytes::new);
        assertEquals(content, Files.readString(file));
    }

    @Test
    void twoWritesOfTheSameFileAtOnceBothLandAWholeFile() throws Exception {
        Path file = folder.resolve("demo.json");
        String first = "{\"a\": \"" + "1".repeat(100_000) + "\"}\n";
        String second = "{\"a\": \"" + "2".repeat(100_000) + "\"}\n";
        ExecutorService writers = Executors.newFixedThreadPool(2);
        try {
            for (int round = 0; round < 50; round++) {
                CyclicBarrier start = new CyclicBarrier(2);
                Future<Void> one = writers.submit(writeAfter(start, file, first));
                Future<Void> two = writers.submit(writeAfter(start, file, second));
                one.get();
                two.get();
                assertTrue(Set.of(first, second).contains(Files.readString(file)));
            }
        } finally {
            writers.shutdownNow();
        }
    }

    @Test
    void aLinkedFileStaysALinkAndItsTargetGetsTheText() throws IOException {
        Path shared = Files.createDirectories(folder.resolve("shared")).resolve("demo.json");
        Files.writeString(shared, "{}\n");
        Path file = Files.createDirectories(folder.resolve("demo")).resolve("demo.json");
        FileSystemSupport.linkOrSkip(file, Path.of("../shared/demo.json"));
        ConfigFileWriter.write(file, "{\"a\": 1}\n");
        assertTrue(Files.isSymbolicLink(file));
        assertEquals("{\"a\": 1}\n", Files.readString(shared));
    }

    private static Callable<Void> writeAfter(CyclicBarrier start, Path file, String content) {
        return () -> {
            start.await();
            ConfigFileWriter.write(file, content);
            return null;
        };
    }

    private record FewBytes(WritableByteChannel channel) implements WritableByteChannel {
        @Override
        public int write(ByteBuffer source) throws IOException {
            int written = channel.write(source.slice(source.position(), Math.min(3, source.remaining())));
            source.position(source.position() + written);
            return written;
        }

        @Override
        public boolean isOpen() {
            return channel.isOpen();
        }

        @Override
        public void close() {
        }
    }
}
