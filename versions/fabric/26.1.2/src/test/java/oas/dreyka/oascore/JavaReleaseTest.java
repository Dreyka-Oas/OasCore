package oas.dreyka.oascore;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import org.junit.jupiter.api.Test;

class JavaReleaseTest {
    private static final int JAVA_RELEASE = 27;
    private static final int CLASS_FILE_MAJOR_OFFSET = 44;

    @Test
    void modClassesAreCompiledForTheRelease() throws IOException {
        assertEquals(JAVA_RELEASE, compiledRelease());
    }

    @Test
    void testsRunOnTheRelease() {
        assertEquals(JAVA_RELEASE, Runtime.version().feature());
    }

    private static int compiledRelease() throws IOException {
        try (InputStream stream = OasCoreMod.class.getResourceAsStream("OasCoreMod.class")) {
            DataInputStream data = new DataInputStream(stream);
            data.readInt();
            data.readUnsignedShort();
            return data.readUnsignedShort() - CLASS_FILE_MAJOR_OFFSET;
        }
    }
}
