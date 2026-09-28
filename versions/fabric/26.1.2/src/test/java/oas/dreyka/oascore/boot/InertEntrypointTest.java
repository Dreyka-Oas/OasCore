package oas.dreyka.oascore.boot;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.fabricmc.api.ModInitializer;
import org.junit.jupiter.api.Test;

class InertEntrypointTest {
    public interface Sample {
        void start();

        int count();

        boolean ready();

        long size();

        double ratio();

        String label();

        default String name() {
            return "sample " + count();
        }
    }

    @Test
    void abstractMethodsDoNothingAndAnswerNeutralValues() {
        Sample sample = InertEntrypoint.of(Sample.class);
        sample.start();
        assertEquals(0, sample.count());
        assertFalse(sample.ready());
        assertEquals(0L, sample.size());
        assertEquals(0d, sample.ratio());
        assertNull(sample.label());
    }

    @Test
    void defaultMethodsRunAsWritten() {
        assertEquals("sample 0", InertEntrypoint.of(Sample.class).name());
    }

    @Test
    void objectMethodsStayUsable() {
        Sample sample = InertEntrypoint.of(Sample.class);
        assertEquals(sample, sample);
        assertNotEquals(sample, InertEntrypoint.of(Sample.class));
        assertEquals(System.identityHashCode(sample), sample.hashCode());
        assertTrue(sample.toString().contains("Sample"));
    }

    @Test
    void modInitializerStartsNothing() {
        assertDoesNotThrow(() -> InertEntrypoint.of(ModInitializer.class).onInitialize());
    }
}
