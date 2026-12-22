package oas.dreyka.oascore.boot;

import java.util.Queue;
import org.slf4j.Logger;
import org.slf4j.event.EventRecordingLogger;
import org.slf4j.event.SubstituteLoggingEvent;
import org.slf4j.helpers.SubstituteLogger;

/** A logger that records its lines for a test. */
public final class TestLogs {
    private TestLogs() {
    }

    public static Logger recording(Queue<SubstituteLoggingEvent> events) {
        return new EventRecordingLogger(new SubstituteLogger("OasCore", events, false), events);
    }
}
