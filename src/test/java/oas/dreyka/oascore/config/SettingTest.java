package oas.dreyka.oascore.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.IntOption;
import oas.dreyka.oascore.api.option.Refusal;
import org.junit.jupiter.api.Test;

/** Checks when an edit is stored, saved and announced. */
class SettingTest {
    private final Slot<Integer> slot = new Slot<>(48);
    private final IntOption option = new IntOption("sleepDistance", 48, 8, 256, slot);
    private final Setting<Integer> setting = new Setting<>("general", Side.RULES, option, slot);
    private final AtomicInteger heard = new AtomicInteger();

    SettingTest() {
        option.onChange(heard::incrementAndGet);
    }

    @Test
    void anAcceptedTextIsStoredAndAnnounced() {
        EditOutcome outcome = setting.submit("", "64", () -> true, changed -> true);
        assertTrue(outcome.isAccepted());
        assertEquals("64", outcome.currentText());
        assertEquals(64, option.get());
        assertEquals(1, heard.get());
    }

    @Test
    void aRefusedTextChangesNothing() {
        EditOutcome outcome = setting.submit("", "999", () -> true, changed -> true);
        assertEquals(Optional.of(Refusal.of(Refusal.Reason.OUT_OF_BOUNDS, "8", "256")), outcome.refusal());
        assertEquals("48", outcome.currentText());
        assertEquals(0, heard.get());
    }

    @Test
    void storingTheSameValueAnnouncesNothing() {
        assertFalse(setting.store(48));
        assertTrue(setting.store(50));
        assertEquals(1, heard.get());
    }

    @Test
    void theSameValueStillRepairsAFileThatIsNotUpToDate() {
        List<Boolean> saves = new ArrayList<>();
        assertTrue(setting.submit("", "48", () -> false, saves::add).isAccepted());
        assertEquals(List.of(false), saves);
        assertEquals(0, heard.get());
    }

    @Test
    void theSameValueIsAcceptedWhenTheRepairCannotBeSaved() {
        assertEquals(EditOutcome.accepted("48"), setting.submit("", "48", () -> false, changed -> false));
    }

    @Test
    void theSameValueOnAnUpToDateFileSavesNothing() {
        List<Boolean> saves = new ArrayList<>();
        assertTrue(setting.submit("", "48", () -> true, saves::add).isAccepted());
        assertEquals(List.of(), saves);
    }

    @Test
    void aChangeThatCannotBeSavedIsRefused() {
        assertEquals(EditOutcome.refused("64", Refusal.of(Refusal.Reason.NOT_SAVED)),
            setting.submit("", "64", () -> true, changed -> false));
    }

    @Test
    void aThrowingListenerDoesNotStopTheOthers() {
        AtomicInteger secondListener = new AtomicInteger();
        option.onChange(() -> {
            throw new RuntimeException("boom");
        });
        option.onChange(secondListener::incrementAndGet);
        EditOutcome outcome = setting.submit("", "100", () -> true, changed -> true);
        assertTrue(outcome.isAccepted());
        assertEquals(1, heard.get());
        assertEquals(1, secondListener.get());
    }

    @Test
    void aListenerErrorDoesNotStopTheOthers() {
        AtomicInteger secondListener = new AtomicInteger();
        option.onChange(() -> {
            throw new NoClassDefFoundError("net/minecraft/client/Minecraft");
        });
        option.onChange(secondListener::incrementAndGet);
        assertTrue(setting.submit("", "100", () -> true, changed -> true).isAccepted());
        assertEquals(1, secondListener.get());
    }
}
