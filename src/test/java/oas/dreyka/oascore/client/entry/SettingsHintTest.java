package oas.dreyka.oascore.client.entry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Clock;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import oas.dreyka.oascore.config.ConfigRegistry;
import oas.dreyka.oascore.config.fixture.TestTexts;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SettingsHintTest {
    @TempDir
    Path oasRoot;

    private final List<ConfigRegistry> opened = new ArrayList<>();
    private int said;

    @AfterEach
    void closeRegistries() throws IOException {
        for (ConfigRegistry registry : opened) {
            registry.close();
        }
        opened.clear();
    }

    @Test
    void theHintIsSaidOnceInTheFirstWorld() {
        SettingsHint hint = startGame();
        play(hint, SettingsHint.DELAY_TICKS - 1, true);
        assertEquals(0, said);
        play(hint, 1000, true);
        assertEquals(1, said);
    }

    @Test
    void theHintIsNotSaidAgainInTheNextWorldNorAtTheNextStart() throws IOException {
        SettingsHint hint = startGame();
        play(hint, 100, true);
        leave(hint);
        play(hint, 100, true);
        assertTrue(Files.readString(file()).contains("\"settingsHint\": false"));
        play(startGame(), 100, true);
        assertEquals(1, said);
    }

    @Test
    void aHintTurnedOffBeforehandIsNeverSaid() throws IOException {
        write("{\"help\": {\"settingsHint\": false}}");
        play(startGame(), 100, true);
        assertEquals(0, said);
    }

    @Test
    void aHintTurnedOnAgainIsSaidOnceMore() throws IOException {
        play(startGame(), 100, true);
        closeRegistries();
        write("{\"help\": {\"settingsHint\": true}}");
        play(startGame(), 100, true);
        play(startGame(), 100, true);
        assertEquals(2, said);
    }

    @Test
    void aPlayerWhoCannotOpenTheScreenHearsItInAWorldWhereItOpens() {
        SettingsHint hint = startGame();
        play(hint, 100, false);
        assertFalse(Files.exists(file()));
        leave(hint);
        play(hint, 100, true);
        assertEquals(1, said);
    }

    @Test
    void aDamagedFileIsRepairedAndTheHintSaidOnce() throws IOException {
        for (String content : List.of("", "{", "[]", "{\"help\": {\"settingsHint\": \"maybe\"}}", "{\"help\": 3}")) {
            said = 0;
            write(content);
            play(startGame(), 100, true);
            play(startGame(), 100, true);
            assertEquals(1, said, content);
            closeRegistries();
        }
    }

    @Test
    void aFileThatCannotBeSavedDoesNotRepeatTheHintInTheSameGame() throws IOException {
        Files.writeString(oasRoot.resolve("oascore"), "a file where the folder should be");
        SettingsHint hint = startGame();
        for (int world = 0; world < 5; world++) {
            play(hint, 100, true);
            leave(hint);
        }
        assertEquals(1, said);
    }

    @Test
    void anyMixOfShortAndLongWorldsSaysItOnceAtMost() throws IOException {
        long seed = System.nanoTime();
        Random random = new Random(seed);
        for (int round = 0; round < 200; round++) {
            said = 0;
            write("{}");
            SettingsHint hint = startGame();
            boolean expected = false;
            for (int world = 0; world < 6; world++) {
                int ticks = random.nextInt(2 * SettingsHint.DELAY_TICKS);
                boolean useful = random.nextBoolean();
                expected |= useful && ticks >= SettingsHint.DELAY_TICKS;
                play(hint, ticks, useful);
                leave(hint);
            }
            assertEquals(expected ? 1 : 0, said, "seed " + seed + " round " + round);
            closeRegistries();
        }
    }

    private SettingsHint startGame() {
        return new SettingsHint(() -> {
            ConfigRegistry registry = new ConfigRegistry(oasRoot, true, Clock.systemUTC(), TestTexts.NONE);
            opened.add(registry);
            return new HintSetting(registry);
        });
    }

    private void play(SettingsHint hint, int ticks, boolean useful) {
        for (int tick = 0; tick < ticks; tick++) {
            hint.tick(true, () -> useful, () -> said++);
        }
    }

    private void leave(SettingsHint hint) {
        hint.tick(false, () -> true, () -> said++);
    }

    private Path file() {
        return oasRoot.resolve("oascore/oascore-client.json");
    }

    private void write(String content) throws IOException {
        Files.createDirectories(file().getParent());
        Files.writeString(file(), content);
    }
}
