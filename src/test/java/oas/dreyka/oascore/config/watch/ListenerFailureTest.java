package oas.dreyka.oascore.config.watch;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Checks which failures end the program. */
class ListenerFailureTest {
    @Test
    void onlyAMachineErrorOtherThanAStackOverflowEndsTheProgram() {
        assertTrue(ListenerFailure.endsTheProgram(new OutOfMemoryError()));
        assertTrue(ListenerFailure.endsTheProgram(new InternalError()));
        assertFalse(ListenerFailure.endsTheProgram(new StackOverflowError()));
        assertFalse(ListenerFailure.endsTheProgram(new NoClassDefFoundError("net/minecraft/client/Minecraft")));
        assertFalse(ListenerFailure.endsTheProgram(new AssertionError("boom")));
        assertFalse(ListenerFailure.endsTheProgram(new IllegalStateException("boom")));
    }

    @Test
    void rethrowIfFatalLetsOnlyTheFatalFailureOut() {
        assertThrows(OutOfMemoryError.class, () -> ListenerFailure.rethrowIfFatal(new OutOfMemoryError()));
        assertDoesNotThrow(() -> ListenerFailure.rethrowIfFatal(new StackOverflowError()));
        assertDoesNotThrow(() -> ListenerFailure.rethrowIfFatal(new IllegalStateException("boom")));
    }
}
