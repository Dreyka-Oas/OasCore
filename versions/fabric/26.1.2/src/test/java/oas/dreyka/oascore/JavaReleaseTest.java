package oas.dreyka.oascore;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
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

    @Test
    void modDeclaresTheReleaseItIsCompiledFor() throws IOException {
        assertEquals(">=" + compiledRelease(), ownMetadata().getAsJsonObject("depends").get("java").getAsString());
    }

    private static JsonObject ownMetadata() throws IOException {
        for (URL url : Collections.list(OasCoreMod.class.getClassLoader().getResources("fabric.mod.json"))) {
            try (Reader reader = new InputStreamReader(url.openStream(), StandardCharsets.UTF_8)) {
                JsonObject metadata = JsonParser.parseReader(reader).getAsJsonObject();
                if ("oascore".equals(metadata.get("id").getAsString())) {
                    return metadata;
                }
            }
        }
        throw new IOException("no fabric.mod.json with id oascore on the test classpath");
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
