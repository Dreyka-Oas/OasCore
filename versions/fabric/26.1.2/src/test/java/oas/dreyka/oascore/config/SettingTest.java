package oas.dreyka.oascore.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicInteger;
import oas.dreyka.oascore.api.Side;
import oas.dreyka.oascore.api.option.IntOption;
import oas.dreyka.oascore.api.option.Refusal;
import org.junit.jupiter.api.Test;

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
        EditOutcome outcome = setting.submit("64", () -> true, () -> true);
        assertTrue(outcome.isAccepted());
        assertEquals("64", outcome.currentText());
        assertEquals(64, option.get());
        assertEquals(1, heard.get());
    }

    @Test
    void aRefusedTextChangesNothing() {
        EditOutcome outcome = setting.submit("999", () -> true, () -> true);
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
    void aThrowingListenerDoesNotStopTheOthers() {
        AtomicInteger secondListener = new AtomicInteger();
        option.onChange(() -> {
            throw new RuntimeException("boom");
        });
        option.onChange(secondListener::incrementAndGet);
        EditOutcome outcome = setting.submit("100", () -> true, () -> true);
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
        assertTrue(setting.submit("100", () -> true, () -> true).isAccepted());
        assertEquals(1, secondListener.get());
    }
}
